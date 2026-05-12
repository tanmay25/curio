package com.curio.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: String,
    val messagesJson: String,
    val subject: String,
    val startedAtMs: Long,
    val durationSeconds: Int,
    val starsEarned: Int
)
