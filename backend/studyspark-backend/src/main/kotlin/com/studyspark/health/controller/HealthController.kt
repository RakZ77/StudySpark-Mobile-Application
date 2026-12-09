package com.studyspark.health.controller

import com.studyspark.health.dto.HealthResponse
import com.studyspark.health.service.HealthService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/health")
class HealthController(
    private val healthService: HealthService
){
    @GetMapping
    fun checkHealth(): HealthResponse {
        return healthService.checkHealth()
    }
}