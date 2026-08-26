package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromCategory(category: EventCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): EventCategory = try {
        EventCategory.valueOf(value)
    } catch (e: Exception) {
        when (value) {
            "ACADEMIC" -> EventCategory.ACADEMIC_ACTIVITY
            "EXAM" -> EventCategory.INTERNAL_ASSESSMENT
            "OTHERS" -> EventCategory.COLLEGE_EVENT
            else -> EventCategory.COLLEGE_EVENT
        }
    }
}

@Database(entities = [CollegeEvent::class, CollegeNotice::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun noticeDao(): NoticeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shree_medha_college.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
