package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY startDate ASC, date ASC")
    fun getAllEvents(): Flow<List<CollegeEvent>>

    @Query("SELECT * FROM events WHERE (startDate <= :dateString AND endDate >= :dateString) OR date = :dateString ORDER BY startTime ASC")
    fun getEventsForDate(dateString: String): Flow<List<CollegeEvent>>

    @Query("SELECT * FROM events WHERE startDate LIKE :yearMonth || '%' OR endDate LIKE :yearMonth || '%' OR date LIKE :yearMonth || '%' ORDER BY startDate ASC")
    fun getEventsForMonth(yearMonth: String): Flow<List<CollegeEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CollegeEvent): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<CollegeEvent>)

    @Update
    suspend fun updateEvent(event: CollegeEvent)

    @Delete
    suspend fun deleteEvent(event: CollegeEvent)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEventById(id: Int)

    @Query("DELETE FROM events")
    suspend fun deleteAllEvents()
}
