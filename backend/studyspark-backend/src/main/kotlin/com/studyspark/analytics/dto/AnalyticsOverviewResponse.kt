package com.studyspark.analytics.dto

data class ContentCountsResponse (
    val materials: Long,
    val decks: Long,
    val flashcards: Long,
    val summaries: Long,
    val conversations: Long
)

data class AnalyticsOverviewResponse (
    val timezone: String,
    val totalStudySeconds: Long,
    val totalSessions: Long,
    val todayStudySeconds: Long,
    val dailyGoalMinutes: Int,
    val dailyGoalProgressPercent: Int,
    val dailyGoalReached: Boolean,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val counts: ContentCountsResponse
)