package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CheckoutReceipt
import com.example.data.ParkingRepository
import com.example.data.local.AppDatabase
import com.example.data.local.ParkingSessionEntity
import com.example.data.local.ParkingSpotEntity
import com.example.data.local.TariffConfigEntity
import com.example.domain.AppThemeMode
import com.example.domain.JalaliDate
import com.example.domain.PersianFormatters
import com.example.domain.PlateInput
import com.example.domain.SessionStatus
import com.example.domain.SpotStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class ParkingDashboardUiState(
    val isLoading: Boolean = true,
    val filteredSpots: List<ParkingSpotEntity> = emptyList(),
    val availableCount: Int = 30,
    val occupiedCount: Int = 0,
    val reservedCount: Int = 0,
    val filterStatus: SpotStatus? = null,
    val searchQuery: String = "",
    val selectedSpot: ParkingSpotEntity? = null,
    val tariffConfig: TariffConfigEntity = TariffConfigEntity(),
    val nowMillis: Long = System.currentTimeMillis(),
    val lastReceipt: CheckoutReceipt? = null
)

data class DailyReportUiState(
    val dayKey: String = PersianFormatters.dayKeyFromMillis(System.currentTimeMillis()),
    val jalaliDateLabel: String = "",
    val isToday: Boolean = true,
    val totalRevenueToman: Long = 0L,
    val completedCount: Int = 0,
    val activeNowCount: Int = 0,
    val reservedNowCount: Int = 0,
    val cancelledCount: Int = 0,
    val averageDurationMinutes: Long = 0L,
    val hourlyEntries: List<Int> = List(24) { 0 },
    val sessions: List<ParkingSessionEntity> = emptyList(),
    val searchQuery: String = "",
    val shareSummaryText: String = ""
)

class ParkingViewModel(
    application: Application,
    private val repository: ParkingRepository
) : AndroidViewModel(application) {

    private val _filterStatus = MutableStateFlow<SpotStatus?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedSpotNumber = MutableStateFlow<Int?>(null)
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val _lastReceipt = MutableStateFlow<CheckoutReceipt?>(null)
    private val _selectedReportDayKey = MutableStateFlow(
        PersianFormatters.dayKeyFromMillis(System.currentTimeMillis())
    )
    private val _reportSearchQuery = MutableStateFlow("")

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val tariffConfig: StateFlow<TariffConfigEntity> = repository.tariffConfigFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TariffConfigEntity()
        )

    @Suppress("UNCHECKED_CAST")
    val dashboardState: StateFlow<ParkingDashboardUiState> = combine(
        repository.spotsFlow,
        _filterStatus,
        _searchQuery,
        _selectedSpotNumber,
        tariffConfig,
        _nowMillis,
        _lastReceipt
    ) { values ->
        val spots = values[0] as List<ParkingSpotEntity>
        val filter = values[1] as SpotStatus?
        val query = values[2] as String
        val selectedNumber = values[3] as Int?
        val config = values[4] as TariffConfigEntity
        val now = values[5] as Long
        val receipt = values[6] as CheckoutReceipt?

        val normalizedQuery = PersianFormatters.toEnglishDigits(query.trim()).lowercase()

        val filtered = spots.filter { spot ->
            val matchesFilter = filter == null || spot.statusEnum == filter
            val matchesQuery = if (normalizedQuery.isEmpty()) {
                true
            } else {
                val spotStrEn = spot.spotNumber.toString()
                val plateEn = PersianFormatters.toEnglishDigits(spot.fullPlateDisplay).lowercase()
                val driver = spot.driverName.lowercase()
                val notes = spot.notes.lowercase()
                spotStrEn.contains(normalizedQuery) ||
                    plateEn.contains(normalizedQuery) ||
                    driver.contains(normalizedQuery) ||
                    notes.contains(normalizedQuery)
            }
            matchesFilter && matchesQuery
        }

        val available = spots.count { it.statusEnum == SpotStatus.AVAILABLE }
        val occupied = spots.count { it.statusEnum == SpotStatus.OCCUPIED }
        val reserved = spots.count { it.statusEnum == SpotStatus.RESERVED }
        val selectedSpot = selectedNumber?.let { num -> spots.firstOrNull { it.spotNumber == num } }

        ParkingDashboardUiState(
            isLoading = spots.isEmpty(),
            filteredSpots = filtered,
            availableCount = available,
            occupiedCount = occupied,
            reservedCount = reserved,
            filterStatus = filter,
            searchQuery = query,
            selectedSpot = selectedSpot,
            tariffConfig = config,
            nowMillis = now,
            lastReceipt = receipt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ParkingDashboardUiState()
    )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val daySessionsFlow = _selectedReportDayKey.flatMapLatest { dayKey ->
        repository.observeSessionsForDay(dayKey)
    }

    val dailyReportState: StateFlow<DailyReportUiState> = combine(
        _selectedReportDayKey,
        daySessionsFlow,
        repository.spotsFlow,
        _reportSearchQuery
    ) { dayKey, daySessions, spots, query ->
        val todayKey = PersianFormatters.dayKeyFromMillis(System.currentTimeMillis())
        val jalali = JalaliDate.fromDayKey(dayKey)
        val jalaliLabel = jalali.formatFull()

        val completed = daySessions.filter { it.status == SessionStatus.COMPLETED.name }
        val cancelled = daySessions.count { it.status == SessionStatus.CANCELLED.name }
        val totalRevenue = completed.sumOf { it.feeAmountToman }
        val avgMinutes = if (completed.isNotEmpty()) {
            completed.sumOf { it.durationMinutes } / completed.size
        } else {
            0L
        }

        val hourlyBuckets = IntArray(24)
        val cal = Calendar.getInstance()
        daySessions.forEach { session ->
            if (session.status != SessionStatus.CANCELLED.name) {
                cal.timeInMillis = session.entryTimeMillis
                val hour = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
                hourlyBuckets[hour]++
            }
        }

        val normalizedQuery = PersianFormatters.toEnglishDigits(query.trim()).lowercase()
        val filteredSessions = daySessions.filter { session ->
            if (normalizedQuery.isEmpty()) {
                true
            } else {
                val spotEn = session.spotNumber.toString()
                val plateEn = PersianFormatters.toEnglishDigits(session.fullPlateDisplay).lowercase()
                val driver = session.driverName.lowercase()
                spotEn.contains(normalizedQuery) ||
                    plateEn.contains(normalizedQuery) ||
                    driver.contains(normalizedQuery)
            }
        }

        val activeNow = spots.count { it.statusEnum == SpotStatus.OCCUPIED }
        val reservedNow = spots.count { it.statusEnum == SpotStatus.RESERVED }

        val shareSummary = buildShareReportText(
            jalaliLabel = jalaliLabel,
            completedCount = completed.size,
            activeNow = activeNow,
            reservedNow = reservedNow,
            totalRevenue = totalRevenue,
            avgMinutes = avgMinutes,
            completedSessions = completed
        )

        DailyReportUiState(
            dayKey = dayKey,
            jalaliDateLabel = jalaliLabel,
            isToday = dayKey == todayKey,
            totalRevenueToman = totalRevenue,
            completedCount = completed.size,
            activeNowCount = activeNow,
            reservedNowCount = reservedNow,
            cancelledCount = cancelled,
            averageDurationMinutes = avgMinutes,
            hourlyEntries = hourlyBuckets.toList(),
            sessions = filteredSessions,
            searchQuery = query,
            shareSummaryText = shareSummary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyReportUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun setFilterStatus(status: SpotStatus?) {
        _filterStatus.value = status
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setReportSearchQuery(query: String) {
        _reportSearchQuery.value = query
    }

    fun openSpot(spotNumber: Int) {
        _nowMillis.value = System.currentTimeMillis()
        _selectedSpotNumber.value = spotNumber
    }

    fun openQuickEntry() {
        val firstEmpty = dashboardState.value.filteredSpots
            .firstOrNull { it.statusEnum == SpotStatus.AVAILABLE }
            ?: run {
                // Check across all spots if filtered view hid available spots
                _filterStatus.value = null
                _searchQuery.value = ""
                null
            }
        viewModelScope.launch {
            val spots = dashboardState.value.filteredSpots
            val target = firstEmpty ?: spots.firstOrNull { it.statusEnum == SpotStatus.AVAILABLE }
            if (target != null) {
                openSpot(target.spotNumber)
            } else {
                _snackbarEvents.emit("ظرفیت هر ۳۰ جایگاه در حال حاضر تکمیل است.")
            }
        }
    }

    fun dismissSpotSheet() {
        _selectedSpotNumber.value = null
    }

    fun registerVehicle(
        spotNumber: Int,
        plate: PlateInput,
        driverName: String,
        driverPhone: String,
        notes: String,
        isReservation: Boolean,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.registerVehicle(
                spotNumber = spotNumber,
                plate = plate,
                driverName = driverName,
                driverPhone = driverPhone,
                notes = notes,
                isReservation = isReservation
            )
            result.onSuccess {
                _nowMillis.value = System.currentTimeMillis()
                _selectedSpotNumber.value = null
                val spotLabel = PersianFormatters.formatInt(spotNumber)
                val actionMsg = if (isReservation) {
                    "جایگاه $spotLabel با موفقیت رزرو شد."
                } else {
                    "ورود خودرو در جایگاه $spotLabel ثبت شد."
                }
                _snackbarEvents.emit(actionMsg)
            }.onFailure { error ->
                onError(error.message ?: "خطا در ثبت اطلاعات جایگاه")
            }
        }
    }

    fun convertReservationToOccupied(spotNumber: Int) {
        viewModelScope.launch {
            repository.convertReservationToOccupied(spotNumber)
                .onSuccess {
                    _nowMillis.value = System.currentTimeMillis()
                    _selectedSpotNumber.value = null
                    val spotLabel = PersianFormatters.formatInt(spotNumber)
                    _snackbarEvents.emit("خودرو وارد جایگاه $spotLabel شد و زمان‌سنج شروع گردید.")
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "خطا در تبدیل رزرو به ورود")
                }
        }
    }

    fun cancelReservation(spotNumber: Int) {
        viewModelScope.launch {
            repository.cancelReservation(spotNumber)
                .onSuccess {
                    _selectedSpotNumber.value = null
                    val spotLabel = PersianFormatters.formatInt(spotNumber)
                    _snackbarEvents.emit("رزرو جایگاه $spotLabel لغو و جایگاه آزاد شد.")
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "خطا در لغو رزرو")
                }
        }
    }

    fun checkoutSpot(spotNumber: Int) {
        viewModelScope.launch {
            repository.checkoutSpot(spotNumber, System.currentTimeMillis())
                .onSuccess { receipt ->
                    _nowMillis.value = System.currentTimeMillis()
                    _selectedSpotNumber.value = null
                    _lastReceipt.value = receipt
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "خطا در ثبت خروج خودرو")
                }
        }
    }

    fun dismissReceipt() {
        _lastReceipt.value = null
    }

    fun updateSpotContactAndNotes(
        spotNumber: Int,
        driverName: String,
        driverPhone: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateSpotContactAndNotes(spotNumber, driverName, driverPhone, notes)
            _snackbarEvents.emit("مشخصات جایگاه به‌روزرسانی شد.")
        }
    }

    fun shiftReportDay(offsetDays: Int) {
        _selectedReportDayKey.value = PersianFormatters.shiftDayKey(
            _selectedReportDayKey.value,
            offsetDays
        )
    }

    fun resetReportDayToToday() {
        _selectedReportDayKey.value = PersianFormatters.dayKeyFromMillis(System.currentTimeMillis())
    }

    fun saveTariffConfig(
        gracePeriodMinutes: Int,
        firstHourFee: Long,
        hourlyFee: Long,
        dailyCapFee: Long,
        themeMode: AppThemeMode
    ) {
        viewModelScope.launch {
            repository.saveTariffConfig(
                gracePeriodMinutes = gracePeriodMinutes,
                firstHourFee = firstHourFee,
                hourlyFee = hourlyFee,
                dailyCapFee = dailyCapFee,
                themeMode = themeMode
            )
            _snackbarEvents.emit("تنظیمات تعرفه و ظاهر ذخیره شد.")
        }
    }

    fun updateThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(themeMode)
        }
    }

    fun clearFinishedHistory() {
        viewModelScope.launch {
            repository.clearFinishedHistory()
            _snackbarEvents.emit("تاریخچه ترددهای تسویه‌شده پاک شد.")
        }
    }

    private fun buildShareReportText(
        jalaliLabel: String,
        completedCount: Int,
        activeNow: Int,
        reservedNow: Int,
        totalRevenue: Long,
        avgMinutes: Long,
        completedSessions: List<ParkingSessionEntity>
    ): String {
        return buildString {
            appendLine("📊 گزارش روزانه پارکینگ اسی پارکی")
            appendLine("📅 تاریخ: $jalaliLabel")
            appendLine("────────────────────")
            appendLine("💰 مجموع درآمد: ${PersianFormatters.formatToman(totalRevenue)}")
            appendLine("🚗 خروج تسویه‌شده: ${PersianFormatters.formatInt(completedCount)} خودرو")
            appendLine("⏱ میانگین توقف: ${PersianFormatters.formatDuration(avgMinutes)}")
            appendLine("🅿️ وضعیت لحظه‌ای: ${PersianFormatters.formatInt(activeNow)} پارک | ${PersianFormatters.formatInt(reservedNow)} رزرو | ${PersianFormatters.formatInt(30 - activeNow - reservedNow)} خالی")
            if (completedSessions.isNotEmpty()) {
                appendLine("────────────────────")
                appendLine("فهرست تسویه‌ها:")
                completedSessions.take(30).forEach { s ->
                    val spot = PersianFormatters.formatInt(s.spotNumber)
                    val plate = PersianFormatters.toPersianDigits(s.fullPlateDisplay)
                    val fee = PersianFormatters.formatToman(s.feeAmountToman)
                    appendLine("• جایگاه $spot | $plate | $fee")
                }
            }
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = AppDatabase.getInstance(application)
                    val repo = ParkingRepository(db)
                    return ParkingViewModel(application, repo) as T
                }
            }
        }
    }
}
