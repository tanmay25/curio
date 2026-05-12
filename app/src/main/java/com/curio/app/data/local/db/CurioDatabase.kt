package com.curio.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.curio.app.data.local.db.dao.ConversationDao
import com.curio.app.data.local.db.entity.ConversationEntity

@Database(
    entities = [ConversationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CurioDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao

    companion object {
        const val DATABASE_NAME = "curio_database"
    }
}
