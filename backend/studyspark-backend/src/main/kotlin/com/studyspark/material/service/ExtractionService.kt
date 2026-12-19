package com.studyspark.material.service

import com.studyspark.ai.client.GeminiClient
import com.studyspark.common.exception.AiServiceException
import com.studyspark.common.exception.BadRequestException
import com.studyspark.common.exception.ConflictException
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.common.storage.FileStorageService
import com.studyspark.material.dto.MaterialTextResponse
import com.studyspark.material.entity.StudyMaterialEntity
import com.studyspark.material.repository.StudyMaterialRepository
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

/** A PDF page with fewer characters than this is treated as an image (a scan), not real text. */
private const val MIN_CHARS_PER_PAGE = 30

@Service
class ExtractionService(
    private val materialRepository: StudyMaterialRepository,
    private val fileStorageService: FileStorageService,
    private val geminiClient: GeminiClient,
    private val pdfTextExtractor: PdfTextExtractor,
    private val eventPublisher: ApplicationEventPublisher
) {

    private val log = LoggerFactory.getLogger(ExtractionService::class.java)

    /** Queues an extraction and returns straight away; the work happens in the background. */
    @Transactional
    fun requestExtraction(userId: UUID, materialId: UUID): MaterialTextResponse {
        val material = findOwnedMaterial(userId, materialId)

        if (material.extractionStatus == "processing") {
            throw ConflictException("Extraction is already in progress")
        }

        material.extractionStatus = "pending"
        materialRepository.saveAndFlush(material)

        eventPublisher.publishEvent(ExtractionRequestedEvent(userId, materialId))
        return material.toTextResponse()
    }

    // Deliberately NOT @Transactional: the Gemini call can take many seconds, and we must not
    // hold a database transaction open while waiting for an external service.
    fun extract(userId: UUID, materialId: UUID): MaterialTextResponse {
        val material = findOwnedMaterial(userId, materialId)

        val storagePath = material.storagePath
            ?: throw BadRequestException("This material has no file to extract text from")
        val mimeType = material.mimeType
            ?: throw BadRequestException("This material has no file type")

        val path = fileStorageService.resolve(storagePath)
        if (!Files.exists(path)) {
            throw ResourceNotFoundException("File not found")
        }

        material.extractionStatus = "processing"
        materialRepository.saveAndFlush(material)

        try {
            val text = readText(materialId, material.materialType, mimeType, path)
            material.extractedText = text.replace("\u0000", "")
            material.extractionStatus = "completed"
        } catch (ex: Exception) {
            material.extractionStatus = "failed"
            saveIfStillExists(material)
            throw ex
        }

        saveIfStillExists(material)
        return material.toTextResponse()
    }

    fun getText(userId: UUID, materialId: UUID): MaterialTextResponse =
        findOwnedMaterial(userId, materialId).toTextResponse()

    /** Chooses the cheapest reliable way to read the file: PDFBox for real PDF text, otherwise Gemini. */
    private fun readText(materialId: UUID, materialType: String, mimeType: String, path: Path): String {
        if (materialType == "pdf") {
            val pdf = pdfTextExtractor.extract(path)
            if (pdf == null) {
                log.info("Material {}: PDFBox could not read this PDF", materialId)
            } else {
                val visible = pdf.text.count { !it.isWhitespace() }
                log.info(
                    "Material {}: PDFBox read {} pages, {} visible chars ({} per page), nul={}, replacement={}, khmer={}",
                    materialId,
                    pdf.pageCount,
                    visible,
                    if (pdf.pageCount > 0) visible / pdf.pageCount else 0,
                    pdf.text.count { it == '\u0000' },
                    pdf.text.count { it == '\uFFFD' },
                    pdf.text.count { it.code in 0x1780..0x17FF }
                )
                if (hasUsableText(pdf)) {
                    log.info("Material {}: text extracted with PDFBox", materialId)
                    return pdf.text
                }
            }
        }

        log.info("Material {}: text extracted with Gemini", materialId)
        return geminiClient.extractText(Files.readAllBytes(path), mimeType)
    }

    private fun hasUsableText(pdf: PdfText): Boolean {
        val visibleChars = pdf.text.count { !it.isWhitespace() }
        val enoughText = pdf.pageCount > 0 && visibleChars / pdf.pageCount >= MIN_CHARS_PER_PAGE
        return enoughText && !containsUnmappedGlyphs(pdf.text) && !containsKhmer(pdf.text)
    }

    // NUL (U+0000) or the replacement character (U+FFFD) mean PDFBox could not map some glyphs to real text.
    private fun containsUnmappedGlyphs(text: String): Boolean =
        text.any { it == '\u0000' || it == '\uFFFD' }

    // Khmer block: U+1780 to U+17FF. Complex-script PDFs can extract in scrambled order, so use Gemini.
    private fun containsKhmer(text: String): Boolean =
        text.any { it.code in 0x1780..0x17FF }

    private fun findOwnedMaterial(userId: UUID, materialId: UUID): StudyMaterialEntity =
        materialRepository.findByIdAndUserId(materialId, userId)
            ?: throw ResourceNotFoundException("Material not found")

    private fun StudyMaterialEntity.toTextResponse() = MaterialTextResponse(
        id = requireNotNull(id),
        extractionStatus = extractionStatus,
        extractedText = extractedText
    )

    // The user may delete the material while the background task runs. Saving then would re-create the row.
    private fun saveIfStillExists(material: StudyMaterialEntity) {
        if (!materialRepository.existsById(requireNotNull(material.id))) {
            throw ResourceNotFoundException("Material was deleted during extraction")
        }
        materialRepository.saveAndFlush(material)
    }
}