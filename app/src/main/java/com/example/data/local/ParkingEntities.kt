package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.AppThemeMode
import com.example.domain.SpotStatus

@Entity(tableName = "parking_spots")
data class ParkingSpotEntity(
    @PrimaryKey val spotNumber: Int,
    val status: String = SpotStatus.AVAILABLE.name,
    val platePart1: String = "",
    val plateLetter: String = "",
    val platePart2: String = "",
    val plateIranCode: String = "",
    val fullPlateDisplay: String = "",
    val isCustomPlate: Boolean = false,
    val driverName: String = "",
    val driverPhone: String = "",
    val notes: String = "",
    val startedAtMillis: Long? = null,
    val activeSessionId: Long? = null
) {
    val statusEnum: SpotStatus
        get() = runCatching { SpotStatus.valueOf(status) }.getOrDefault(SpotStatus.AVAILABLE)
}

@Entity(tableName = "parking_sessions")
data class ParkingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val spotNumber: Int,
    val fullPlateDisplay: String,
    val platePart1: String = "",
    val plateLetter: String = "",
    val platePart2: String = "",
    val plateIranCode: String = "",
    val isCustomPlate: Boolean = false,
    val driverName: String = "",
    val driverPhone: String = "",
    val notes: String = "",
    val status: String,
    val entryTimeMillis: Long,
    val exitTimeMillis: Long? = null,
    val durationMinutes: Long = 0L,
    val feeAmountToman: Long = 0L,
    val dayKey: String
)

@Entity(tableName = "tariff_config")
data class TariffConfigEntity(
    @PrimaryKey val id: Int = 1,
    val gracePeriodMinutes: Int = 15,
    val firstHourFee: Long = 20_000L,
    val hourlyFee: Long = 15_000L,
    val dailyCapFee: Long = 150_000L,
    val themeMode: String = AppThemeMode.DARK.name
) {
    val themeModeEnum: AppThemeMode
        get() = runCatching { AppThemeMode.valueOf(themeMode) }.getOrDefault(AppThemeMode.DARK)
}
