package com.studyspark.common.storage

import org.slf4j.LoggerFactory
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.UUID

@Service
class FileStorageService(properties: StorageProperties) {

    private val log = LoggerFactory.getLogger(FileStorageService::class.java)
    private val root: Path = Paths.get(properties.uploadDir).toAbsolutePath().normalize()

    init {
        Files.createDirectories(root)
    }

    /** Saves the file under [subDirectory] with a generated name and returns its relative path. */
    fun store(file: MultipartFile, subDirectory: String, extension: String): String {
        val relativePath = "$subDirectory/${UUID.randomUUID()}.$extension"
        val target = resolve(relativePath)

        Files.createDirectories(target.parent)
        file.inputStream.use { Files.copy(it, target) }
        return relativePath
    }

    fun delete(relativePath: String) {
        Files.deleteIfExists(resolve(relativePath))
    }

    /** Turns a stored relative path into a real path, refusing anything that escapes the root folder. */
    fun resolve(relativePath: String): Path {
        val resolved = root.resolve(relativePath).normalize()
        check(resolved.startsWith(root)) { "Invalid storage path" }
        return resolved
    }

    /** Deletes the files once the surrounding transaction has committed (or right away if there is none). */
    fun deleteAfterCommit(relativePaths: List<String>) {
        if (relativePaths.isEmpty()) return

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
                override fun afterCommit() {
                    relativePaths.forEach { deleteQuietly(it) }
                }
            })
        } else {
            relativePaths.forEach { deleteQuietly(it) }
        }
    }

    private fun deleteQuietly(relativePath: String) {
        try {
            delete(relativePath)
        } catch (ex: Exception) {
            log.warn("Could not delete stored file {}: {}", relativePath, ex.message)
        }
    }
}