package com.innofy.flightecho.persistence.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.innofy.flightecho.persistence.entities.ObjectEntity

@Dao
interface ObjectDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(value: ObjectEntity): Long

    @Query("SELECT * FROM objects WHERE id = :id")
    suspend fun getById(id: Long): ObjectEntity?

    @Query("SELECT * FROM objects WHERE flightId = :flightId")
    suspend fun getByFlightId(flightId: Long): ObjectEntity?

    @Query("SELECT * FROM objects WHERE flightId = :flightId")
    suspend fun getAllByFlightId(flightId: Long): List<ObjectEntity>

    @Query(
        """
        SELECT * FROM objects
        WHERE flightId = :flightId
        AND trackingId = :trackingId
        LIMIT 1
    """
    )
    suspend fun getByFlightAndTrackingId(flightId: Long, trackingId: Int): ObjectEntity?

    @Query("SELECT * FROM objects ORDER BY id DESC")
    suspend fun getAll(): List<ObjectEntity>

    @Delete
    suspend fun delete(value: ObjectEntity)
}