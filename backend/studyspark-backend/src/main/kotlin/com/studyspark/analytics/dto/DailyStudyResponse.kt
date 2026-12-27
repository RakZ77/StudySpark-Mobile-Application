package com.studyspark.analytics.dto

import java.time.LocalDate

data class DailyStudyResponse (
    val date: LocalDate,
    val studySeconds: Long,
    val sessionCount: Int
)