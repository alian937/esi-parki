package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ParkingSpotDao {
    @Query("SELECT * FROM parking_spots ORDER BY spotNumber ASC")
    fun observeAllSpots(): Flow<List<ParkingSpotEntity>>

    @Query("SELECT * FROM parking_spots WHERE spotNumber = :spotNumber LIMIT 1")
    suspend fun getSpot(spotNumber: Int): ParkingSpotEntity?

    @Query(
        "SELECT * FROM parking_spots " +
            "WHERE fullPlateDisplay = :plate AND status != 'AVAILABLE' LIMIT 1"
    )
    suspend fun getActiveSpotByPlate(plate: String): ParkingSpotEntity?

    @Query("SELECT COUNT(*) FROM parking_spots")
    suspend fun countSpots(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSpots(spots: List<ParkingSpotEntity>)

    @Update
    suspend fun updateSpot(spot: ParkingSpotEntity)
}

@Dao
interface ParkingSessionDao {
    @Query("SELECT * FROM parking_sessions WHERE dayKey = :dayKey ORDER BY entryTimeMillis DESC")
    fun observeSessionsForDay(dayKey: String): Flow<List<ParkingSessionEntity>>

    @Query("SELECT * FROM parking_sessions ORDER BY entryTimeMillis DESC")
    fun observeAllSessions(): Flow<List<ParkingSessionEntity>>

    @Query("SELECT * FROM parking_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): ParkingSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ParkingSessionEntity): Long

    @Update
    suspend fun updateSession(session: ParkingSessionEntity)

    @Query("DELETE FROM parking_sessions WHERE status IN ('COMPLETED', 'CANCELLED')")
    suspend fun deleteFinishedSessions()
}

@Dao
interface TariffConfigDao {
    @Query("SELECT * FROM tariff_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<TariffConfigEntity?>

    @Query("SELECT * FROM tariff_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): TariffConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: TariffConfigEntity)
}
