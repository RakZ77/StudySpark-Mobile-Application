package com.studyspark.material.service

import org.springframework.core.io.Resource

data class MaterialFile (
    val resource: Resource,
    val mimeType: String,
    val fileName: String,
)