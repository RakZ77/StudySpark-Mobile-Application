package com.studyspark.ai.service

import com.studyspark.common.exception.BadRequestException
import com.studyspark.common.exception.ConflictException
import com.studyspark.material.entity.StudyMaterialEntity
import org.springframework.stereotype.Component

/** Longer materials are rejected for now; splitting very long texts into chunks is a later improvement. */
private const val MAX_MATERIAL_CHARS = 200_000

@Component
class MaterialTextReader {

    /** Returns the material's extracted text, or throws if it is not ready to be used by the AI. */
    fun readableText(material: StudyMaterialEntity): String {
        when (material.extractionStatus) {
            "pending", "processing" -> throw ConflictException("Text extraction is not finished yet")
            "failed" -> throw BadRequestException("Text extraction failed for this material. Retry the extraction first")
        }

        val text = material.extractedText
        if (text.isNullOrBlank()) {
            throw BadRequestException("No readable text was found in this material")
        }
        if (text.length > MAX_MATERIAL_CHARS) {
            throw BadRequestException("This material is too long to use at once")
        }
        return text
    }
}