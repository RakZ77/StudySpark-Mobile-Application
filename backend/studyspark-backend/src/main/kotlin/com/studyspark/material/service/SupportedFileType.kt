package com.studyspark.material.service

enum class SupportedFileType(
    val materialType: String,
    val mimeType: String,
    val extension: String
) {
    PDF("pdf", "application/pdf", "pdf"),
    JPEG("image", "image/jpeg", "jpg"),
    PNG("image", "image/png", "png");

    companion object {
        fun detect(header: ByteArray): SupportedFileType? = when {
            header.startsWith(0x25, 0x50, 0x44, 0x46, 0x2D) -> PDF
            header.startsWith(0xFF, 0xD8, 0xFF) -> JPEG
            header.startsWith(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A) -> PNG
            else -> null
        }

        private fun ByteArray.startsWith(vararg prefix: Int): Boolean =
            size >= prefix.size && prefix.indices.all { (this[it].toInt() and 0xFF) == prefix[it] }
    }
}