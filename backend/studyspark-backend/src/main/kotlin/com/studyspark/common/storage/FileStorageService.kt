package com.studyspark.common.storage

import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.UUID

@Service
class FileStorageService(properties: StorageProperties) {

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
}