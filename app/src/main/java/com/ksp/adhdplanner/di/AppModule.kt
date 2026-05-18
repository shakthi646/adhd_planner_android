package com.ksp.adhdplanner.di

import android.content.Context
import androidx.room.Room
import com.ksp.adhdplanner.data.local.ADHDDatabase
import com.ksp.adhdplanner.data.local.dao.FocusSessionDao
import com.ksp.adhdplanner.data.local.dao.RoutineDao
import com.ksp.adhdplanner.data.local.dao.TaskDao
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
    fun provideDatabase(@ApplicationContext context: Context): ADHDDatabase =
        Room.databaseBuilder(context, ADHDDatabase::class.java, ADHDDatabase.NAME)
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides fun provideTaskDao(db: ADHDDatabase): TaskDao = db.taskDao()
    @Provides fun provideRoutineDao(db: ADHDDatabase): RoutineDao = db.routineDao()
    @Provides fun provideFocusSessionDao(db: ADHDDatabase): FocusSessionDao = db.focusSessionDao()
}
