package com.studyspark.common

import org.springframework.security.oauth2.jwt.Jwt
import java.util.UUID

fun Jwt.userId(): UUID = UUID.fromString(this.subject)