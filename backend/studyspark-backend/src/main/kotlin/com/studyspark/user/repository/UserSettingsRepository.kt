package com.studyspark.user.repository

import com.studyspark.user.entity.UserSettingsEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserSettingsRepository : JpaRepository<UserSettingsEntity, UUID> {
    fun findByUserId(userId: UUID): UserSettingsEntity?
}