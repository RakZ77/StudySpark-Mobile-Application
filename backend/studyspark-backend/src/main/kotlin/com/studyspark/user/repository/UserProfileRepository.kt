package com.studyspark.user.repository

import com.studyspark.user.entity.UserProfileEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserProfileRepository : JpaRepository<UserProfileEntity, UUID> {
    fun findUserById(id: UUID): UserProfileEntity?
}