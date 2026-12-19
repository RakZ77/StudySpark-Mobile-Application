package com.studyspark.material.service

import com.studyspark.material.repository.StudyMaterialRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class ExtractionRecovery(
    private val materialRepository: StudyMaterialRepository
) {

    private val log = LoggerFactory.getLogger(ExtractionRecovery::class.java)

    @EventListener(ApplicationReadyEvent::class)
    @Transactional
    fun markInterruptedExtractionsAsFailed() {
        val count = materialRepository.markProcessingAsFailed()
        if (count > 0) {
            log.warn("Marked {} interrupted extraction(s) as failed", count)
        }
    }
}