package com.studyspark.user.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "user_settings")
class UserSettingsEntity(
    @Column(name = "user_id", nullable = false, unique = true)
    var userId: UUID,

    @Column(name = "daily_study_goal", nullable = false)
    var dailyStudyGoal: Int = 60,

    @Column(name = "notifications_enabled", nullable = false)
    var notificationsEnabled : Boolean = true,

    @Column(name = "theme", nullable = false, length = 20)
    var theme: String = "system"
    ) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime? = null
}