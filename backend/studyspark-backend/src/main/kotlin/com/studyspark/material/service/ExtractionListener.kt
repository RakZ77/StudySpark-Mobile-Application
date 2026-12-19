package com.studyspark.material.service

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class ExtractionListener(
    private val extractionService: ExtractionService
) {

    private val log = LoggerFactory.getLogger(ExtractionListener::class.java)

    @Async("extractionExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onExtractionRequested(event: ExtractionRequestedEvent) {
        try {
            extractionService.extract(event.userId, event.materialId)
        } catch (ex: Exception) {
            // Nobody is waiting for this thread's result, so log it. The material is already marked failed.
            log.warn("Background extraction failed for material {}: {}", event.materialId, ex.message)
        }
    }
}