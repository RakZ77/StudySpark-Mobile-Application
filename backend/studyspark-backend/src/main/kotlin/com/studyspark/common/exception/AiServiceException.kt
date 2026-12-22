package com.studyspark.common.exception

class AiServiceException(message: String, val retryable: Boolean = false) : RuntimeException(message)