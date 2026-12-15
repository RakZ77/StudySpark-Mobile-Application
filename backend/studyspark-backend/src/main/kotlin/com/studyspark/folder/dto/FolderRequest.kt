package com.studyspark.folder.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class FolderRequest(

    @field:NotBlank(message = "Folder name is required")
    @field:Size(max = 100, message = "Folder name must be at most 100 characters")
    val name: String
)