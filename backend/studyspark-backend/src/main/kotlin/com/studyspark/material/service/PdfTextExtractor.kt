package com.studyspark.material.service

import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.io.IOException
import java.nio.file.Path

data class PdfText(
    val text: String,
    val pageCount: Int
)

@Component
class PdfTextExtractor {

    private val log = LoggerFactory.getLogger(PdfTextExtractor::class.java)

    /** Reads the text layer of a PDF. Returns null if the file cannot be read as a PDF. */
    fun extract(path: Path): PdfText? =
        try {
            Loader.loadPDF(path.toFile()).use { document ->
                PdfText(
                    text = PDFTextStripper().getText(document).trim(),
                    pageCount = document.numberOfPages
                )
            }
        } catch (ex: IOException) {
            log.warn("PDFBox could not read the PDF: {}", ex.message)
            null
        }
}