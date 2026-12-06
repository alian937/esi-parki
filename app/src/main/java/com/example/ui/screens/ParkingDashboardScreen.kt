package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ParkingSpotEntity
import com.example.data.local.TariffConfigEntity
import com.example.domain.JalaliDate
import com.example.domain.PersianFormatters
import com.example.domain.SpotStatus
import com.example.domain.TariffCalculator
import com.example.ui.ParkingDashboardUiState
import com.example.ui.components.IranianPlateBadge
import com.example.ui.theme.LocalParkingColors

@Composable
fun ParkingDashboardScreen(
    uiState: ParkingDashboardUiState,
    onSpotClick: (Int) -> Unit,
    onQuickEntryClick: () -> Unit,
    onFilterChange: (SpotStatus?) -> Unit,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val parkingColors = LocalParkingColors.current
    val todayJalali = remember(uiState.nowMillis) {
        JalaliDate.fromMillis(uiState.nowMillis).formatFull()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Top Brand + Live Date + Total Capacity Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "اسی پارکی",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = todayJalali,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = parkingColors.availableContainer,
                    border = BorderStroke(1.dp, parkingColors.availableBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(parkingColors.available)
                        )
                        Text(
                            text = "${PersianFormatters.formatInt(uiState.availableCount)} از ۳۰ خالی",
                            style = MaterialTheme.typography.labelLarge,
                            color = parkingColors.available,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live 3-Status Summary Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusSummaryPill(
                    title = "خالی",
                    count = uiState.availableCount,
                    accentColor = parkingColors.available,
                    containerColor = parkingColors.availableContainer,
                    borderColor = parkingColors.availableBorder,
                    selected = uiState.filterStatus == SpotStatus.AVAILABLE,
                    onClick = {
                        onFilterChange(
                            if (uiState.filterStatus == SpotStatus.AVAILABLE) null else SpotStatus.AVAILABLE
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("summary_available")
                )
                StatusSummaryPill(
                    title = "پارک‌شده",
                    count = uiState.occupiedCount,
                    accentColor = parkingColors.occupied,
                    containerColor = parkingColors.occupiedContainer,
                    borderColor = parkingColors.occupiedBorder,
                    selected = uiState.filterStatus == SpotStatus.OCCUPIED,
                    onClick = {
                        onFilterChange(
                            if (uiState.filterStatus == SpotStatus.OCCUPIED) null else SpotStatus.OCCUPIED
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("summary_occupied")
                )
                StatusSummaryPill(
                    title = "رزرو",
                    count = uiState.reservedCount,
                    accentColor = parkingColors.reserved,
                    containerColor = parkingColors.reservedContainer,
                    borderColor = parkingColors.reservedBorder,
                    selected = uiState.filterStatus == SpotStatus.RESERVED,
                    onClick = {
                        onFilterChange(
                            if (uiState.filterStatus == SpotStatus.RESERVED) null else SpotStatus.RESERVED
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("summary_reserved")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Field
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("جستجوی پلاک، راننده یا شماره جایگاه (۱ تا ۳۰)...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "جستجو"
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "پاک کردن جستجو"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_search_input")
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.filterStatus == null,
                    onClick = { onFilterChange(null) },
                    label = { Text("همه (۳۰)") },
                    modifier = Modifier.testTag("filter_all")
                )
                FilterChip(
                    selected = uiState.filterStatus == SpotStatus.AVAILABLE,
                    onClick = { onFilterChange(SpotStatus.AVAILABLE) },
                    label = { Text("خالی (${PersianFormatters.formatInt(uiState.availableCount)})") },
                    modifier = Modifier.testTag("filter_available")
                )
                FilterChip(
                    selected = uiState.filterStatus == SpotStatus.OCCUPIED,
                    onClick = { onFilterChange(SpotStatus.OCCUPIED) },
                    label = { Text("پارک‌شده (${PersianFormatters.formatInt(uiState.occupiedCount)})") },
                    modifier = Modifier.testTag("filter_occupied")
                )
                FilterChip(
                    selected = uiState.filterStatus == SpotStatus.RESERVED,
                    onClick = { onFilterChange(SpotStatus.RESERVED) },
                    label = { Text("رزرو (${PersianFormatters.formatInt(uiState.reservedCount)})") },
                    modifier = Modifier.testTag("filter_reserved")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 30-Spot Grid (1 to 30)
            if (uiState.filteredSpots.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalParking,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "جایگاهی با این مشخصات یافت نشد.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 108.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("parking_spots_grid")
                ) {
                    items(
                        items = uiState.filteredSpots,
                        key = { it.spotNumber }
                    ) { spot ->
                        SpotGridCard(
                            spot = spot,
                            tariffConfig = uiState.tariffConfig,
                            nowMillis = uiState.nowMillis,
                            onClick = { onSpotClick(spot.spotNumber) }
                        )
                    }
                }
            }
        }

        // Quick Entry FAB
        ExtendedFloatingActionButton(
            onClick = onQuickEntryClick,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "ورود سریع"
                )
            },
            text = { Text("ورود سریع", fontWeight = FontWeight.Bold) },
            containerColor = parkingColors.available,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("quick_entry_fab")
        )
    }
}

@Composable
private fun StatusSummaryPill(
    title: String,
    count: Int,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accentColor.copy(alpha = 0.22f) else containerColor,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else borderColor
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = PersianFormatters.formatInt(count),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun SpotGridCard(
    spot: ParkingSpotEntity,
    tariffConfig: TariffConfigEntity,
    nowMillis: Long,
    onClick: () -> Unit
) {
    val parkingColors = LocalParkingColors.current
    val status = spot.statusEnum

    val targetContainer = when (status) {
        SpotStatus.AVAILABLE -> parkingColors.availableContainer
        SpotStatus.OCCUPIED -> parkingColors.occupiedContainer
        SpotStatus.RESERVED -> parkingColors.reservedContainer
    }
    val targetBorder = when (status) {
        SpotStatus.AVAILABLE -> parkingColors.availableBorder
        SpotStatus.OCCUPIED -> parkingColors.occupiedBorder
        SpotStatus.RESERVED -> parkingColors.reservedBorder
    }
    val accentColor = when (status) {
        SpotStatus.AVAILABLE -> parkingColors.available
        SpotStatus.OCCUPIED -> parkingColors.occupied
        SpotStatus.RESERVED -> parkingColors.reserved
    }

    val containerColor by animateColorAsState(targetValue = targetContainer, label = "spotBg")
    val borderColor by animateColorAsState(targetValue = targetBorder, label = "spotBorder")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("spot_card_${spot.spotNumber}"),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Spot Number + Status Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = PersianFormatters.formatInt(spot.spotNumber),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                when (status) {
                    SpotStatus.AVAILABLE -> Text(
                        text = "خالی",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    SpotStatus.OCCUPIED -> Icon(
                        imageVector = Icons.Filled.DirectionsCar,
                        contentDescription = "پارک‌شده",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    SpotStatus.RESERVED -> Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "رزرو",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Middle & Bottom Content by Status
            when (status) {
                SpotStatus.AVAILABLE -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalParking,
                            contentDescription = "آماده پذیرش",
                            tint = accentColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ثبت پلاک",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                SpotStatus.RESERVED -> {
                    IranianPlateBadge(
                        platePart1 = spot.platePart1,
                        plateLetter = spot.plateLetter,
                        platePart2 = spot.platePart2,
                        plateIranCode = spot.plateIranCode,
                        fullPlateDisplay = spot.fullPlateDisplay,
                        isCustomPlate = spot.isCustomPlate,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "رزرو شده",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        spot.startedAtMillis?.let {
                            Text(
                                text = PersianFormatters.formatClockTime(it),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                SpotStatus.OCCUPIED -> {
                    val entry = spot.startedAtMillis ?: nowMillis
                    val breakdown = remember(entry, nowMillis, tariffConfig) {
                        TariffCalculator.calculate(
                            entryTimeMillis = entry,
                            exitTimeMillis = nowMillis,
                            gracePeriodMinutes = tariffConfig.gracePeriodMinutes,
                            firstHourFee = tariffConfig.firstHourFee,
                            hourlyFee = tariffConfig.hourlyFee,
                            dailyCapFee = tariffConfig.dailyCapFee
                        )
                    }

                    IranianPlateBadge(
                        platePart1 = spot.platePart1,
                        plateLetter = spot.plateLetter,
                        platePart2 = spot.platePart2,
                        plateIranCode = spot.plateIranCode,
                        fullPlateDisplay = spot.fullPlateDisplay,
                        isCustomPlate = spot.isCustomPlate,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = PersianFormatters.formatCompactDuration(breakdown.durationMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = "${PersianFormatters.formatNumberWithCommas(breakdown.totalFee)} ت",
                            style = MaterialTheme.typography.labelSmall,
                            color = parkingColors.available,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
