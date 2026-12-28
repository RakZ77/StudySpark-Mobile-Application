package com.studyspark.quiz.service

import com.studyspark.analytics.entity.LearningProgressEntity
import com.studyspark.analytics.repository.LearningProgressRepository
import com.studyspark.common.exception.BadRequestException
import com.studyspark.common.exception.ConflictException
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.quiz.dto.AnswerResultResponse
import com.studyspark.quiz.dto.AttemptResponse
import com.studyspark.quiz.dto.AttemptResultResponse
import com.studyspark.quiz.dto.ResultOptionResponse
import com.studyspark.quiz.dto.SubmitAttemptRequest
import com.studyspark.quiz.entity.QuizAttemptAnswerEntity
import com.studyspark.quiz.entity.QuizAttemptEntity
import com.studyspark.quiz.entity.QuizOptionEntity
import com.studyspark.quiz.entity.QuizQuestionEntity
import com.studyspark.quiz.repository.QuizAttemptAnswerRepository
import com.studyspark.quiz.repository.QuizAttemptRepository
import com.studyspark.quiz.repository.QuizOptionRepository
import com.studyspark.quiz.repository.QuizQuestionRepository
import com.studyspark.quiz.repository.QuizRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.OffsetDateTime
import java.util.UUID
import kotlin.math.roundToInt

@Service
class QuizAttemptService(
    private val quizRepository: QuizRepository,
    private val questionRepository: QuizQuestionRepository,
    private val optionRepository: QuizOptionRepository,
    private val attemptRepository: QuizAttemptRepository,
    private val answerRepository: QuizAttemptAnswerRepository,
    private val progressRepository: LearningProgressRepository
) {

    @Transactional
    fun startAttempt(userId: UUID, quizId: UUID): AttemptResponse {
        quizRepository.findByIdAndUserId(quizId, userId)
            ?: throw ResourceNotFoundException("Quiz not found")

        val totalPoints = questionRepository.sumPoints(quizId)
        if (totalPoints <= 0) {
            throw BadRequestException("This quiz has no questions")
        }

        val attempt = attemptRepository.saveAndFlush(
            QuizAttemptEntity(
                userId = userId,
                quizId = quizId,
                totalPoints = totalPoints.toInt(),
                startedAt = OffsetDateTime.now()
            )
        )
        return attempt.toResponse()
    }

    @Transactional(readOnly = true)
    fun getAttempts(userId: UUID, quizId: UUID): List<AttemptResponse> {
        quizRepository.findByIdAndUserId(quizId, userId)
            ?: throw ResourceNotFoundException("Quiz not found")
        return attemptRepository.findAllByQuizIdAndUserIdOrderByStartedAtDesc(quizId, userId)
            .map { it.toResponse() }
    }

    @Transactional
    fun submitAttempt(userId: UUID, attemptId: UUID, request: SubmitAttemptRequest): AttemptResultResponse {
        val attempt = findOwnedAttempt(userId, attemptId)
        if (attempt.completedAt != null) {
            throw ConflictException("This attempt was already submitted")
        }

        val quiz = quizRepository.findById(attempt.quizId).orElseThrow { ResourceNotFoundException("Quiz not found") }
        val questions = questionRepository.findAllByQuizIdOrderByPositionAsc(attempt.quizId)
        val optionsByQuestion = loadOptions(questions)

        // 1. Validate what the student sent.
        val chosen = HashMap<UUID, UUID>()
        for (answer in request.answers) {
            val questionId = requireNotNull(answer.questionId)
            val optionId = requireNotNull(answer.selectedOptionId)

            val options = optionsByQuestion[questionId]
                ?: throw BadRequestException("An answer refers to a question that is not in this quiz")
            if (options.none { it.id == optionId }) {
                throw BadRequestException("An answer refers to an option that does not belong to its question")
            }
            if (chosen.put(questionId, optionId) != null) {
                throw BadRequestException("There is more than one answer for the same question")
            }
        }

        // 2. Grade: one stored row per question, including the ones left unanswered.
        val now = OffsetDateTime.now()
        var earnedPoints = 0
        var correctCount = 0
        val rows = ArrayList<QuizAttemptAnswerEntity>()

        for (question in questions) {
            val selectedId = chosen[question.id]
            val isCorrect = selectedId != null &&
                    optionsByQuestion[question.id].orEmpty().any { it.id == selectedId && it.correct }

            if (isCorrect) {
                earnedPoints += question.points
                correctCount++
            }
            rows.add(
                QuizAttemptAnswerEntity(
                    attemptId = requireNotNull(attempt.id),
                    questionId = requireNotNull(question.id),
                    selectedOptionId = selectedId,
                    correct = isCorrect,
                    answeredAt = now
                )
            )
        }
        answerRepository.saveAll(rows)

        attempt.score = BigDecimal(earnedPoints).setScale(2)
        attempt.completedAt = now
        attemptRepository.saveAndFlush(attempt)

        // 3. Feed the material's learning progress (only if the quiz is still linked to a material).
        quiz.materialId?.let { updateProgress(userId, it, questions.size, correctCount, now) }

        return buildResult(attempt, questions, optionsByQuestion, rows)
    }

    @Transactional(readOnly = true)
    fun getResult(userId: UUID, attemptId: UUID): AttemptResultResponse {
        val attempt = findOwnedAttempt(userId, attemptId)
        if (attempt.completedAt == null) {
            throw ConflictException("This attempt has not been submitted yet")
        }

        val questions = questionRepository.findAllByQuizIdOrderByPositionAsc(attempt.quizId)
        val answers = answerRepository.findAllByAttemptId(requireNotNull(attempt.id))
        return buildResult(attempt, questions, loadOptions(questions), answers)
    }

    private fun updateProgress(userId: UUID, materialId: UUID, answered: Int, correct: Int, now: OffsetDateTime) {
        val progress = progressRepository.findByUserIdAndMaterialId(userId, materialId)
            ?: LearningProgressEntity(userId = userId, materialId = materialId)

        progress.totalReviews += answered
        progress.correctReviews += correct
        progress.lastStudiedAt = now
        progress.masteryLevel = BigDecimal(progress.correctReviews * 100)
            .divide(BigDecimal(progress.totalReviews), 2, RoundingMode.HALF_UP)

        progressRepository.save(progress)
    }

    private fun loadOptions(questions: List<QuizQuestionEntity>): Map<UUID, List<QuizOptionEntity>> =
        if (questions.isEmpty()) {
            emptyMap()
        } else {
            optionRepository.findAllByQuestionIdInOrderByPositionAsc(questions.map { requireNotNull(it.id) })
                .groupBy { it.questionId }
        }

    private fun findOwnedAttempt(userId: UUID, attemptId: UUID): QuizAttemptEntity =
        attemptRepository.findByIdAndUserId(attemptId, userId)
            ?: throw ResourceNotFoundException("Quiz attempt not found")

    private fun buildResult(
        attempt: QuizAttemptEntity,
        questions: List<QuizQuestionEntity>,
        optionsByQuestion: Map<UUID, List<QuizOptionEntity>>,
        answers: List<QuizAttemptAnswerEntity>
    ): AttemptResultResponse {
        val answerByQuestion = answers.associateBy { it.questionId }

        return AttemptResultResponse(
            attempt = attempt.toResponse(),
            answers = questions.map { question ->
                val options = optionsByQuestion[question.id].orEmpty()
                val answer = answerByQuestion[question.id]

                AnswerResultResponse(
                    questionId = requireNotNull(question.id),
                    questionText = question.questionText,
                    points = question.points,
                    position = question.position,
                    selectedOptionId = answer?.selectedOptionId,
                    correctOptionId = options.firstOrNull { it.correct }?.id,
                    correct = answer?.correct == true,
                    options = options.map {
                        ResultOptionResponse(requireNotNull(it.id), it.optionText, it.position, it.correct)
                    }
                )
            }
        )
    }

    private fun QuizAttemptEntity.toResponse() = AttemptResponse(
        id = requireNotNull(id),
        quizId = quizId,
        startedAt = startedAt,
        completedAt = completedAt,
        score = score?.toDouble(),
        totalPoints = totalPoints,
        percent = score?.let {
            if (totalPoints > 0) (it.toDouble() * 100 / totalPoints).roundToInt() else 0
        }
    )
}