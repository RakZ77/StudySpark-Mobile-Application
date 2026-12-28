package com.studyspark.analytics.controller

import com.studyspark.analytics.dto.AnalyticsOverviewResponse
import com.studyspark.analytics.dto.DailyStudyResponse
import com.studyspark.analytics.dto.MasteryResponse
import com.studyspark.analytics.dto.MaterialStudyResponse
import com.studyspark.analytics.service.AnalyticsService
import com.studyspark.common.userId
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/analytics")
class AnalyticsController(
    private val analyticsService: AnalyticsService
) {

    @GetMapping("/overview")
    fun getOverview(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) timezone: String?
    ): AnalyticsOverviewResponse =
        analyticsService.getOverview(jwt.userId(), timezone)

    @GetMapping("/daily")
    fun getDaily(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(defaultValue = "7") days: Int,
        @RequestParam(required = false) timezone: String?
    ): List<DailyStudyResponse> =
        analyticsService.getDaily(jwt.userId(), days, timezone)

    @GetMapping("/materials")
    fun getMaterialStats(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(defaultValue = "10") limit: Int
    ): List<MaterialStudyResponse> =
        analyticsService.getMaterialStats(jwt.userId(), limit)

    @GetMapping("/mastery")
    fun getMastery(@AuthenticationPrincipal jwt: Jwt): List<MasteryResponse> =
        analyticsService.getMastery(jwt.userId())
}