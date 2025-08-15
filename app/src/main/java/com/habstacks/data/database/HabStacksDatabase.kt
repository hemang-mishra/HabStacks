package com.habstacks.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [HabitStackEntity::class, TaskEntity::class], version = 1, exportSchema = false)
@TypeConverters(SchedulingConverter::class)
abstract class HabStacksDatabase : RoomDatabase() {
    abstract fun habitStackDao(): HabitStackDao

    companion object {
        @Volatile
        private var INSTANCE: HabStacksDatabase? = null

        fun getDatabase(context: Context): HabStacksDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabStacksDatabase::class.java,
                    "habstacks_database"
                )
                .fallbackToDestructiveMigration()
                .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
