package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY isImportant DESC, id DESC")
    fun getAllNotices(): Flow<List<CollegeNotice>>

    @Query("SELECT * FROM notices WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY isImportant DESC, id DESC")
    fun searchNotices(query: String): Flow<List<CollegeNotice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: CollegeNotice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notices: List<CollegeNotice>)

    @Update
    suspend fun updateNotice(notice: CollegeNotice)

    @Delete
    suspend fun deleteNotice(notice: CollegeNotice)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: Int)

    @Query("DELETE FROM notices")
    suspend fun deleteAllNotices()
}
