package com.curio.app.di

import android.content.Context
import androidx.room.Room
import com.curio.app.data.local.db.CurioDatabase
import com.curio.app.data.local.db.dao.ConversationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CurioDatabase =
        Room.databaseBuilder(
            context,
            CurioDatabase::class.java,
            CurioDatabase.DATABASE_NAME
        ).build()

    @Provides
    @Singleton
    fun provideConversationDao(db: CurioDatabase): ConversationDao = db.conversationDao()
}
