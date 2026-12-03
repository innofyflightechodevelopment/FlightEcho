package com.innofy.flightecho.persistence.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import com.innofy.flightecho.persistence.dto.FlightWithObjects
import com.innofy.flightecho.persistence.entities.FlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {
    @Insert
    suspend fun insert(flight: FlightEntity): Long

    @Query("SELECT * FROM flights WHERE id = :id")
    suspend fun getById(id: Long): FlightEntity?

    @Query("SELECT * FROM flights WHERE name = :name")
    suspend fun getByName(name: String): FlightEntity?

    @Query(
        """
        SELECT 
            flights.*,
            COALESCE(
                (SELECT MAX(frames.simTime) - MIN(frames.simTime)
                 FROM frames
                 INNER JOIN objects ON frames.objectId = objects.id
                 WHERE objects.flightId = flights.id AND objects.isUser = 1),
                0.0
            ) AS duration,
            (SELECT f.closestAirport
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = flights.id AND o.isUser = 1 AND f.closestAirport IS NOT NULL AND f.closestAirport != ''
             ORDER BY f.simTime ASC
             LIMIT 1) AS departureAirport,
            (SELECT f.closestAirport
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = flights.id AND o.isUser = 1 AND f.closestAirport IS NOT NULL AND f.closestAirport != ''
             ORDER BY f.simTime DESC
             LIMIT 1) AS arrivalAirport
        FROM flights
        WHERE id = :id
    """
    )
    suspend fun getByIdWithObjects(id: Long): FlightWithObjects?

    @Query("SELECT * FROM flights ORDER BY id DESC")
    suspend fun getAll(): List<FlightEntity>

    @Query(
        """
        SELECT 
            flights.*,
            COALESCE(
                (SELECT MAX(frames.simTime) - MIN(frames.simTime)
                 FROM frames
                 INNER JOIN objects ON frames.objectId = objects.id
                 WHERE objects.flightId = flights.id AND objects.isUser = 1),
                0.0
            ) AS duration,
            (SELECT f.closestAirport
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = flights.id AND o.isUser = 1 AND f.closestAirport IS NOT NULL AND f.closestAirport != ''
             ORDER BY f.simTime ASC
             LIMIT 1) AS departureAirport,
            (SELECT f.closestAirport
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = flights.id AND o.isUser = 1 AND f.closestAirport IS NOT NULL AND f.closestAirport != ''
             ORDER BY f.simTime DESC
             LIMIT 1) AS arrivalAirport
        FROM flights
        ORDER BY id DESC
    """
    )
    suspend fun getAllWithObjects(): List<FlightWithObjects>

    @Query("SELECT * FROM flights ORDER BY id DESC")
    suspend fun getFlow(): List<FlightEntity>

    @Query(
        """
        SELECT 
            flights.*,
            COALESCE(
                (SELECT MAX(frames.simTime) - MIN(frames.simTime)
                 FROM frames
                 INNER JOIN objects ON frames.objectId = objects.id
                 WHERE objects.flightId = flights.id AND objects.isUser = 1),
                0.0
            ) AS duration,
            (SELECT f.closestAirport
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = flights.id AND o.isUser = 1 AND f.closestAirport IS NOT NULL AND f.closestAirport != ''
             ORDER BY f.simTime ASC
             LIMIT 1) AS departureAirport,
            (SELECT f.closestAirport
             FROM frames f
             INNER JOIN objects o ON f.objectId = o.id
             WHERE o.flightId = flights.id AND o.isUser = 1 AND f.closestAirport IS NOT NULL AND f.closestAirport != ''
             ORDER BY f.simTime DESC
             LIMIT 1) AS arrivalAirport
        FROM flights
        ORDER BY id DESC
    """
    )
    fun getFlowWithObjects(): Flow<List<FlightWithObjects>>

    @Delete
    suspend fun delete(flight: FlightEntity)
}