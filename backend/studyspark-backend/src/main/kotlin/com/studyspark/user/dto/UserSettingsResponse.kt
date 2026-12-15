package com.studyspark.user.dto

data class UserSettingsResponse (
    val dailyStudyGoal: Int,
    val notificationsEnabled: Boolean,
    val theme: String
)