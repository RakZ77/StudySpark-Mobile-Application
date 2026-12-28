package com.studyspark.analytics.service

import com.studyspark.ai.repository.AiConversationRepository
import com.studyspark.ai.repository.SummaryRepository
import com.studyspark.analytics.dto.AnalyticsOverviewResponse
import com.studyspark.analytics.dto.ContentCountsResponse
import com.studyspark.analytics.dto.DailyStudyResponse
import com.studyspark.analytics.dto.MasteryResponse
import com.studyspark.analytics.dto.MaterialStudyResponse
import com.studyspark.analytics.repository.LearningProgressRepository
import com.studyspark.analytics.repository.StudySessionRepository
import com.studyspark.flashcard.repository.FlashcardDeckRepository
import com.studyspark.flashcard.repository.FlashcardRepository
import com.studyspark.material.repository.StudyMaterialRepository
import com.studyspark.user.repository.UserSettingsRepository
import org.apache.coyote.BadRequestException
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/** A local day counts as a "study day" once the student has studied at least this long. */
private const val MIN_STUDY_DAY_SECONDS = 60L
private const val STREAK_LOOKBACK_DAYS = 365L
private const val DEFAULT_DAILY_GOAL_MINUTES = 60

private data class DayTotal(val seconds: Long, val sessions: Int)

@Service
class AnalyticsService (
    private val sessionRepository: StudySessionRepository,
    private val materialRepository: StudyMaterialRepository,
    private val deckRepository: FlashcardDeckRepository,
    private val cardRepository: FlashcardRepository,
    private val summaryRepository: SummaryRepository,
    private val conversationRepository: AiConversationRepository,
    private val settingsRepository: UserSettingsRepository,
    private val progressRepository: LearningProgressRepository
){

    @Transactional(readOnly = true)
    fun getOverview(userId: UUID, timezone: String?): AnalyticsOverviewResponse {
        val zone = parseZone(timezone)
        val today = LocalDate.now(zone)
        val totals = dayTotals(userId, zone, today.minusDays(STREAK_LOOKBACK_DAYS - 1))

        val studyDays = totals.filterValues { it.seconds >= MIN_STUDY_DAY_SECONDS }.keys.toSortedSet()

        val todaySeconds = totals[today]?.seconds ?: 0L
        val goalMinutes = settingsRepository.findByUserId(userId)?.dailyStudyGoal ?: DEFAULT_DAILY_GOAL_MINUTES
        val goalSeconds = goalMinutes * 60L

        return AnalyticsOverviewResponse(
            timezone = zone.id,
            totalStudySeconds = sessionRepository.sumDurationSeconds(userId),
            totalSessions = sessionRepository.countByUserIdAndEndedAtIsNotNull(userId),
            todayStudySeconds = todaySeconds,
            dailyGoalMinutes = goalMinutes,
            dailyGoalProgressPercent = if (goalSeconds <= 0) 0 else (todaySeconds * 100 / goalSeconds).coerceAtMost(100).toInt(),
            dailyGoalReached = goalSeconds > 0 && todaySeconds >= goalSeconds,
            currentStreakDays = currentStreak(studyDays, today),
            longestStreakDays = longestStreak(studyDays),
            counts = ContentCountsResponse(
                materials = materialRepository.countByUserId(userId),
                decks = deckRepository.countByUserId(userId),
                flashcards = cardRepository.countByOwner(userId),
                summaries = summaryRepository.countByUserId(userId),
                conversations = conversationRepository.countByUserId(userId)
            )
        )
    }

    @Transactional(readOnly = true)
    fun getDaily(userId: UUID, days: Int, timezone: String?): List<DailyStudyResponse>{
        val zone = parseZone(timezone)
        val count = days.coerceIn(1, 90)
        val firstDay = LocalDate.now(zone).minusDays(count - 1L)
        val totals = dayTotals(userId, zone, firstDay)

        return (0 until count).map { offset ->
            val date = firstDay.plusDays(offset.toLong())
            DailyStudyResponse(date, totals[date]?.seconds ?: 0L, totals[date]?.sessions ?: 0)
        }
    }

    @Transactional(readOnly = true)
    fun getMaterialStats(userId: UUID, limit: Int): List<MaterialStudyResponse> {
        val stats = sessionRepository.findStudyTimeByMaterial(userId, PageRequest.of(0, limit.coerceIn(1, 50)))
        if (stats.isEmpty()) return emptyList()

        val titles = materialRepository.findAllById(stats.map { it.materialId }).associate { it.id to it.title }
        return stats.mapNotNull { stat ->
            val title = titles[stat.materialId] ?: return@mapNotNull null
            MaterialStudyResponse(stat.materialId, title, stat.totalSeconds, stat.sessionCount)
        }
    }

    @Transactional(readOnly = true)
    fun getMastery(userId: UUID): List<MasteryResponse> {
        val rows = progressRepository.findAllByUserIdOrderByLastStudiedAtDesc(userId)
        if (rows.isEmpty()) return emptyList()

        val titles = materialRepository.findAllById(rows.map { it.materialId }).associate { it.id to it.title }
        return rows.mapNotNull { row ->
            val title = titles[row.materialId] ?: return@mapNotNull null
            MasteryResponse(
                materialId = row.materialId,
                title = title,
                masteryLevel = row.masteryLevel.toDouble(),
                totalAnswers = row.totalReviews,
                correctAnswers = row.correctReviews,
                lastStudiedAt = row.lastStudiedAt
            )
        }
    }

    // Groups closed sessions by the local day they started on.
    private fun dayTotals(userId: UUID, zone: ZoneId, firstDay: LocalDate): Map<LocalDate, DayTotal> =
        sessionRepository
            .findByUserIdAndEndedAtIsNotNullAndStartedAtGreaterThanEqualOrderByStartedAtAsc(
                userId,
                firstDay.atStartOfDay(zone).toOffsetDateTime()
            )
            .groupBy { it.startedAt.atZoneSameInstant(zone).toLocalDate() }
            .mapValues { (_, sessions) ->
                DayTotal(sessions.sumOf { it.durationSeconds.toLong() }, sessions.size)
            }

    /** Consecutive study days ending today, or ending yesterday if the student has not studied yet today. */
    private fun currentStreak(studyDays: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in studyDays) today else today.minusDays(1)
        var streak = 0
        while (day in studyDays) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }

    private fun longestStreak(sortedStudyDays: Set<LocalDate>): Int {
        var longest = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in sortedStudyDays) {
            run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
            longest= maxOf(longest, run)
            previous = day
        }
        return longest
    }

    private fun parseZone(timezone: String?): ZoneId =
        try {
            ZoneId.of(timezone?.takeIf { it.isNotBlank() } ?: "UTC")
        } catch (ex: DateTimeException) {
            throw BadRequestException("Unknown timezone")
        }
}