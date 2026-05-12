package com.curio.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.curio.app.data.local.db.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conversation: ConversationEntity): Long

    @Query("SELECT * FROM conversations ORDER BY startedAtMs DESC LIMIT 50")
    fun getRecentConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations ORDER BY startedAtMs DESC LIMIT 50")
    suspend fun getRecentConversationsList(): List<ConversationEntity>

    @Query("DELETE FROM conversations")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM conversations")
    suspend fun getCount(): Int

    @Query("SELECT SUM(starsEarned) FROM conversations")
    suspend fun getTotalStars(): Int?

    @Query("SELECT SUM(durationSeconds) FROM conversations WHERE startedAtMs >= :startOfDayMs")
    suspend fun getTodayUsageSeconds(startOfDayMs: Long): Int?
}
