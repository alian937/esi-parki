package com.example.data

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.ParkingSessionEntity
import com.example.data.local.ParkingSpotEntity
import com.example.data.local.TariffConfigEntity
import com.example.domain.AppThemeMode
import com.example.domain.PersianFormatters
import com.example.domain.PlateInput
import com.example.domain.SessionStatus
import com.example.domain.SpotStatus
import com.example.domain.TariffBreakdown
import com.example.domain.TariffCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class CheckoutReceipt(
    val spotNumber: Int,
    val fullPlateDisplay: String,
    val breakdown: TariffBreakdown
)

class ParkingRepository(private val database: AppDatabase) {
    private val spotDao = database.spotDao()
    private val sessionDao = database.sessionDao()
    private val tariffDao = database.tariffConfigDao()

    val spotsFlow: Flow<List<ParkingSpotEntity>> = spotDao.observeAllSpots()
    val allSessionsFlow: Flow<List<ParkingSessionEntity>> = sessionDao.observeAllSessions()
    val tariffConfigFlow: Flow<TariffConfigEntity> =
        tariffDao.observeConfig().map { it ?: TariffConfigEntity() }

    fun observeSessionsForDay(dayKey: String): Flow<List<ParkingSessionEntity>> =
        sessionDao.observeSessionsForDay(dayKey)

    suspend fun ensureInitialized() {
        database.withTransaction {
            if (spotDao.countSpots() < TOTAL_SPOTS) {
                val initialSpots = (1..TOTAL_SPOTS).map { number ->
                    ParkingSpotEntity(spotNumber = number)
                }
                spotDao.insertSpots(initialSpots)
            }
            if (tariffDao.getConfig() == null) {
                tariffDao.upsertConfig(TariffConfigEntity())
            }
        }
    }

    suspend fun registerVehicle(
        spotNumber: Int,
        plate: PlateInput,
        driverName: String,
        driverPhone: String,
        notes: String,
        isReservation: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<Unit> {
        if (!plate.isValid()) {
            return Result.failure(IllegalArgumentException("شماره پلاک واردشده معتبر نیست."))
        }
        val canonicalPlate = plate.toCanonicalDisplay()

        return database.withTransaction {
            val currentSpot = spotDao.getSpot(spotNumber)
                ?: return@withTransaction Result.failure(IllegalStateException("جایگاه یافت نشد."))
            if (currentSpot.statusEnum != SpotStatus.AVAILABLE) {
                return@withTransaction Result.failure(
                    IllegalStateException("این جایگاه در حال حاضر خالی نیست.")
                )
            }

            val existingActiveSpot = spotDao.getActiveSpotByPlate(canonicalPlate)
            if (existingActiveSpot != null) {
                val spotLabel = PersianFormatters.formatInt(existingActiveSpot.spotNumber)
                return@withTransaction Result.failure(
                    IllegalStateException("این پلاک هم‌اکنون در جایگاه $spotLabel ثبت شده است.")
                )
            }

            val sessionStatus = if (isReservation) SessionStatus.RESERVED else SessionStatus.ACTIVE
            val spotStatus = if (isReservation) SpotStatus.RESERVED else SpotStatus.OCCUPIED

            val sessionId = sessionDao.insertSession(
                ParkingSessionEntity(
                    spotNumber = spotNumber,
                    fullPlateDisplay = canonicalPlate,
                    platePart1 = if (plate.isCustom) "" else plate.part1.trim(),
                    plateLetter = if (plate.isCustom) "" else plate.letter.trim(),
                    platePart2 = if (plate.isCustom) "" else plate.part2.trim(),
                    plateIranCode = if (plate.isCustom) "" else plate.iranCode.trim(),
                    isCustomPlate = plate.isCustom,
                    driverName = driverName.trim(),
                    driverPhone = driverPhone.trim(),
                    notes = notes.trim(),
                    status = sessionStatus.name,
                    entryTimeMillis = nowMillis,
                    dayKey = PersianFormatters.dayKeyFromMillis(nowMillis)
                )
            )

            spotDao.updateSpot(
                currentSpot.copy(
                    status = spotStatus.name,
                    platePart1 = if (plate.isCustom) "" else plate.part1.trim(),
                    plateLetter = if (plate.isCustom) "" else plate.letter.trim(),
                    platePart2 = if (plate.isCustom) "" else plate.part2.trim(),
                    plateIranCode = if (plate.isCustom) "" else plate.iranCode.trim(),
                    fullPlateDisplay = canonicalPlate,
                    isCustomPlate = plate.isCustom,
                    driverName = driverName.trim(),
                    driverPhone = driverPhone.trim(),
                    notes = notes.trim(),
                    startedAtMillis = nowMillis,
                    activeSessionId = sessionId
                )
            )
            Result.success(Unit)
        }
    }

    suspend fun convertReservationToOccupied(
        spotNumber: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<Unit> {
        return database.withTransaction {
            val spot = spotDao.getSpot(spotNumber)
                ?: return@withTransaction Result.failure(IllegalStateException("جایگاه یافت نشد."))
            if (spot.statusEnum != SpotStatus.RESERVED) {
                return@withTransaction Result.failure(
                    IllegalStateException("این جایگاه در وضعیت رزرو نیست.")
                )
            }

            val session = spot.activeSessionId?.let { sessionDao.getSessionById(it) }
            if (session != null) {
                sessionDao.updateSession(
                    session.copy(
                        status = SessionStatus.ACTIVE.name,
                        entryTimeMillis = nowMillis,
                        dayKey = PersianFormatters.dayKeyFromMillis(nowMillis)
                    )
                )
            }

            spotDao.updateSpot(
                spot.copy(
                    status = SpotStatus.OCCUPIED.name,
                    startedAtMillis = nowMillis
                )
            )
            Result.success(Unit)
        }
    }

    suspend fun cancelReservation(
        spotNumber: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<Unit> {
        return database.withTransaction {
            val spot = spotDao.getSpot(spotNumber)
                ?: return@withTransaction Result.failure(IllegalStateException("جایگاه یافت نشد."))
            if (spot.statusEnum != SpotStatus.RESERVED) {
                return@withTransaction Result.failure(
                    IllegalStateException("این جایگاه در وضعیت رزرو نیست.")
                )
            }

            val session = spot.activeSessionId?.let { sessionDao.getSessionById(it) }
            if (session != null) {
                sessionDao.updateSession(
                    session.copy(
                        status = SessionStatus.CANCELLED.name,
                        exitTimeMillis = nowMillis
                    )
                )
            }

            spotDao.updateSpot(ParkingSpotEntity(spotNumber = spotNumber))
            Result.success(Unit)
        }
    }

    suspend fun checkoutSpot(
        spotNumber: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<CheckoutReceipt> {
        return database.withTransaction {
            val spot = spotDao.getSpot(spotNumber)
                ?: return@withTransaction Result.failure(IllegalStateException("جایگاه یافت نشد."))
            if (spot.statusEnum != SpotStatus.OCCUPIED) {
                return@withTransaction Result.failure(
                    IllegalStateException("خودرویی در این جایگاه پارک نیست.")
                )
            }

            val config = tariffDao.getConfig() ?: TariffConfigEntity()
            val entryMillis = spot.startedAtMillis ?: nowMillis
            val breakdown = TariffCalculator.calculate(
                entryTimeMillis = entryMillis,
                exitTimeMillis = nowMillis,
                gracePeriodMinutes = config.gracePeriodMinutes,
                firstHourFee = config.firstHourFee,
                hourlyFee = config.hourlyFee,
                dailyCapFee = config.dailyCapFee
            )

            val session = spot.activeSessionId?.let { sessionDao.getSessionById(it) }
            if (session != null) {
                sessionDao.updateSession(
                    session.copy(
                        status = SessionStatus.COMPLETED.name,
                        exitTimeMillis = nowMillis,
                        durationMinutes = breakdown.durationMinutes,
                        feeAmountToman = breakdown.totalFee,
                        dayKey = PersianFormatters.dayKeyFromMillis(nowMillis)
                    )
                )
            } else {
                sessionDao.insertSession(
                    ParkingSessionEntity(
                        spotNumber = spotNumber,
                        fullPlateDisplay = spot.fullPlateDisplay,
                        platePart1 = spot.platePart1,
                        plateLetter = spot.plateLetter,
                        platePart2 = spot.platePart2,
                        plateIranCode = spot.plateIranCode,
                        isCustomPlate = spot.isCustomPlate,
                        driverName = spot.driverName,
                        driverPhone = spot.driverPhone,
                        notes = spot.notes,
                        status = SessionStatus.COMPLETED.name,
                        entryTimeMillis = entryMillis,
                        exitTimeMillis = nowMillis,
                        durationMinutes = breakdown.durationMinutes,
                        feeAmountToman = breakdown.totalFee,
                        dayKey = PersianFormatters.dayKeyFromMillis(nowMillis)
                    )
                )
            }

            spotDao.updateSpot(ParkingSpotEntity(spotNumber = spotNumber))
            Result.success(
                CheckoutReceipt(
                    spotNumber = spotNumber,
                    fullPlateDisplay = spot.fullPlateDisplay,
                    breakdown = breakdown
                )
            )
        }
    }

    suspend fun updateSpotContactAndNotes(
        spotNumber: Int,
        driverName: String,
        driverPhone: String,
        notes: String
    ) {
        database.withTransaction {
            val spot = spotDao.getSpot(spotNumber) ?: return@withTransaction
            spotDao.updateSpot(
                spot.copy(
                    driverName = driverName.trim(),
                    driverPhone = driverPhone.trim(),
                    notes = notes.trim()
                )
            )
            spot.activeSessionId?.let { sessionId ->
                sessionDao.getSessionById(sessionId)?.let { session ->
                    sessionDao.updateSession(
                        session.copy(
                            driverName = driverName.trim(),
                            driverPhone = driverPhone.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            }
        }
    }

    suspend fun saveTariffConfig(
        gracePeriodMinutes: Int,
        firstHourFee: Long,
        hourlyFee: Long,
        dailyCapFee: Long,
        themeMode: AppThemeMode
    ) {
        tariffDao.upsertConfig(
            TariffConfigEntity(
                id = 1,
                gracePeriodMinutes = gracePeriodMinutes.coerceAtLeast(0),
                firstHourFee = firstHourFee.coerceAtLeast(0L),
                hourlyFee = hourlyFee.coerceAtLeast(0L),
                dailyCapFee = dailyCapFee.coerceAtLeast(0L),
                themeMode = themeMode.name
            )
        )
    }

    suspend fun updateThemeMode(themeMode: AppThemeMode) {
        val current = tariffDao.getConfig() ?: TariffConfigEntity()
        tariffDao.upsertConfig(current.copy(themeMode = themeMode.name))
    }

    suspend fun clearFinishedHistory() {
        sessionDao.deleteFinishedSessions()
    }

    companion object {
        const val TOTAL_SPOTS = 30
    }
}
