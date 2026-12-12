package com.montana.sololevelingsystem.di

import android.content.Context
import androidx.room.Room
import com.montana.sololevelingsystem.data.local.*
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "solo_leveling_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun providePlayerDao(database: AppDatabase): PlayerDao = database.playerDao()
    @Provides
    fun provideMissionDao(database: AppDatabase): MissionDao = database.missionDao()
    @Provides
    fun provideCoreDao(database: AppDatabase): CoreDao = database.coreDao()
    @Provides
    fun provideEnemyDao(database: AppDatabase): EnemyDao = database.enemyDao()
    @Provides
    fun provideShadowDao(database: AppDatabase): ShadowDao = database.shadowDao()
}
