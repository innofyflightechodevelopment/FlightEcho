package com.innofy.flightecho.persistence.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import com.innofy.flightecho.persistence.dto.FrameWithObject
import com.innofy.flightecho.persistence.entities.FrameEntity
import kotlin.time.Duration

@Dao
interface FrameDao {
    @Insert
    suspend fun insert(frame: FrameEntity): Long

    @Insert
    @Transaction
    suspend fun insertBatch(frames: List<FrameEntity>)

    @Query("SELECT * FROM frames WHERE id = :id")
    suspend fun getById(id: Long): FrameEntity?

    @Query("SELECT * FROM frames WHERE flightId = :flightId")
    suspend fun getByFlightId(flightId: Long): FrameEntity?

    @Query("SELECT * FROM frames WHERE flightId = :flightId")
    suspend fun getAllByFlightId(flightId: Long): List<FrameEntity>

    @Query("SELECT * FROM frames WHERE objectId = :objectId")
    suspend fun getAllByObjectId(objectId: Long): List<FrameEntity>

    @Query(
        """
        SELECT frames.*,
        objects.id AS object_id,
        objects.flightId AS object_flightId,
        objects.trackingId AS object_trackingId,
        objects.startTime AS object_startTime,
        objects.isUser AS object_isUser,
        objects.profileId AS object_profileId,
        objects.category AS object_category,
        objects.modelName AS object_modelName,
        objects.tailNumber AS object_tailNumber,
        objects.flightNumber AS object_flightNumber,
        COALESCE(
            (SELECT MAX(f.simTime) - MIN(f.simTime)
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = :flightId AND o.isUser = 1),
            0.0
        ) AS duration
        FROM frames
        INNER JOIN objects ON frames.objectId = objects.id
        WHERE frames.flightId = :flightId
        AND simTime BETWEEN (objects.startTime + :start) AND (objects.startTime + :end)
        ORDER BY simTime ASC
    """
    )
    suspend fun getByTimeRangeWithObject(
        flightId: Long,
        start: Duration,
        end: Duration
    ): List<FrameWithObject>

    @Query(
        """
    SELECT * FROM frames
    WHERE objectId = :objectId
    AND simTime >= :timestamp
    ORDER BY simTime ASC
    LIMIT :limit
"""
    )
    suspend fun getFrames(
        objectId: Long,
        timestamp: Duration,
        limit: Int
    ): List<FrameEntity>

    @Query("SELECT * FROM frames ORDER BY id DESC")
    suspend fun getAll(): List<FrameEntity>

    @Delete
    suspend fun delete(frame: FrameEntity)
}