package com.studyspark.common.exception

import java.time.OffsetDateTime

data class ErrorResponse (
    val status: Int,
    val error : String,
    val message: String,
    val fieldErrors: Map<String, String>? = null,
    val timestamp : OffsetDateTime = OffsetDateTime.now()
){
}