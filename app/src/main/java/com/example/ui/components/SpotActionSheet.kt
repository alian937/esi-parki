package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CheckoutReceipt
import com.example.data.local.ParkingSpotEntity
import com.example.data.local.TariffConfigEntity
import com.example.domain.PersianFormatters
import com.example.domain.PlateInput
import com.example.domain.SpotStatus
import com.example.domain.TariffCalculator
import com.example.ui.theme.LocalParkingColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotActionSheet(
    spot: ParkingSpotEntity,
    tariffConfig: TariffConfigEntity,
    nowMillis: Long,
    onDismiss: () -> Unit,
    onRegister: (
        spotNumber: Int,
        plate: PlateInput,
        driverName: String,
        driverPhone: String,
        notes: String,
        isReservation: Boolean,
        onError: (String) -> Unit
    ) -> Unit,
    onConvertReservation: (Int) -> Unit,
    onCancelReservation: (Int) -> Unit,
    onCheckout: (Int) -> Unit,
    onUpdateDetails: (spotNumber: Int, name: String, phone: String, notes: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val parkingColors = LocalParkingColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val (accentColor, statusLabel) = when (spot.statusEnum) {
                        SpotStatus.AVAILABLE -> parkingColors.available to "جایگاه خالی"
                        SpotStatus.OCCUPIED -> parkingColors.occupied to "خودرو پارک‌شده"
                        SpotStatus.RESERVED -> parkingColors.reserved to "رزرو شده"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "شماره ${PersianFormatters.formatInt(spot.spotNumber)}",
                            color = accentColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Column {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        spot.startedAtMillis?.let { started ->
                            Text(
                                text = "ثبت‌شده در ساعت ${PersianFormatters.formatClockTime(started)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_spot_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "بستن"
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            when (spot.statusEnum) {
                SpotStatus.AVAILABLE -> AvailableSpotSheetBody(
                    spotNumber = spot.spotNumber,
                    onRegister = onRegister
                )
                SpotStatus.RESERVED -> ReservedSpotSheetBody(
                    spot = spot,
                    onConvert = { onConvertReservation(spot.spotNumber) },
                    onCancel = { onCancelReservation(spot.spotNumber) }
                )
                SpotStatus.OCCUPIED -> OccupiedSpotSheetBody(
                    spot = spot,
                    tariffConfig = tariffConfig,
                    nowMillis = nowMillis,
                    onCheckout = { onCheckout(spot.spotNumber) },
                    onUpdateDetails = { name, phone, notes ->
                        onUpdateDetails(spot.spotNumber, name, phone, notes)
                    }
                )
            }
        }
    }
}

@Composable
private fun AvailableSpotSheetBody(
    spotNumber: Int,
    onRegister: (
        spotNumber: Int,
        plate: PlateInput,
        driverName: String,
        driverPhone: String,
        notes: String,
        isReservation: Boolean,
        onError: (String) -> Unit
    ) -> Unit
) {
    var plate by remember(spotNumber) { mutableStateOf(PlateInput()) }
    var isReservation by remember(spotNumber) { mutableStateOf(false) }
    var driverName by remember(spotNumber) { mutableStateOf("") }
    var driverPhone by remember(spotNumber) { mutableStateOf("") }
    var notes by remember(spotNumber) { mutableStateOf("") }
    var errorMessage by remember(spotNumber) { mutableStateOf<String?>(null) }
    val parkingColors = LocalParkingColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "نوع عملیات",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = !isReservation,
                onClick = {
                    isReservation = false
                    errorMessage = null
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text("ثبت ورود فوری") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("action_type_entry")
            )
            FilterChip(
                selected = isReservation,
                onClick = {
                    isReservation = true
                    errorMessage = null
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.BookmarkAdded,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text("رزرو جایگاه") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("action_type_reserve")
            )
        }

        Text(
            text = "پلاک خودرو",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IranianPlateInputEditor(
            value = plate,
            onValueChange = {
                plate = it
                errorMessage = null
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = driverName,
                onValueChange = { driverName = it },
                label = { Text("نام راننده (اختیاری)") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("driver_name_input")
            )
            OutlinedTextField(
                value = driverPhone,
                onValueChange = { driverPhone = PersianFormatters.toEnglishDigits(it).take(11) },
                label = { Text("شماره تماس (اختیاری)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .weight(1f)
                    .testTag("driver_phone_input")
            )
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("یادداشت (اختیاری)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notes_input")
        )

        errorMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
        }

        val btnColor = if (isReservation) parkingColors.reserved else parkingColors.available
        Button(
            onClick = {
                onRegister(
                    spotNumber,
                    plate,
                    driverName,
                    driverPhone,
                    notes,
                    isReservation
                ) { err -> errorMessage = err }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = btnColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_register_button")
        ) {
            Icon(
                imageVector = if (isReservation) Icons.Filled.EventAvailable else Icons.Filled.LocalParking,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isReservation) {
                    "ثبت رزرو جایگاه ${PersianFormatters.formatInt(spotNumber)}"
                } else {
                    "ثبت ورود در جایگاه ${PersianFormatters.formatInt(spotNumber)}"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ReservedSpotSheetBody(
    spot: ParkingSpotEntity,
    onConvert: () -> Unit,
    onCancel: () -> Unit
) {
    val parkingColors = LocalParkingColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IranianPlateBadge(
            platePart1 = spot.platePart1,
            plateLetter = spot.plateLetter,
            platePart2 = spot.platePart2,
            plateIranCode = spot.plateIranCode,
            fullPlateDisplay = spot.fullPlateDisplay,
            isCustomPlate = spot.isCustomPlate,
            compact = false,
            modifier = Modifier.fillMaxWidth()
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = parkingColors.reservedContainer,
            border = BorderStroke(1.dp, parkingColors.reservedBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "مشخصات رزرو",
                    style = MaterialTheme.typography.titleSmall,
                    color = parkingColors.reserved,
                    fontWeight = FontWeight.Bold
                )
                if (spot.driverName.isNotBlank()) {
                    InfoRow("نام راننده", spot.driverName)
                }
                if (spot.driverPhone.isNotBlank()) {
                    InfoRow("شماره تماس", PersianFormatters.toPersianDigits(spot.driverPhone))
                }
                if (spot.notes.isNotBlank()) {
                    InfoRow("یادداشت", spot.notes)
                }
                spot.startedAtMillis?.let {
                    InfoRow("زمان ثبت رزرو", PersianFormatters.formatClockTime(it))
                }
            }
        }

        Button(
            onClick = onConvert,
            colors = ButtonDefaults.buttonColors(containerColor = parkingColors.available),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("convert_reservation_button")
        ) {
            Icon(imageVector = Icons.Filled.DirectionsCar, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "تبدیل به ورود (خودرو رسید)",
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onCancel,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = parkingColors.occupied),
            border = BorderStroke(1.dp, parkingColors.occupied.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("cancel_reservation_button")
        ) {
            Text(text = "لغو رزرو و آزادسازی جایگاه")
        }
    }
}

@Composable
private fun OccupiedSpotSheetBody(
    spot: ParkingSpotEntity,
    tariffConfig: TariffConfigEntity,
    nowMillis: Long,
    onCheckout: () -> Unit,
    onUpdateDetails: (String, String, String) -> Unit
) {
    val parkingColors = LocalParkingColors.current
    val entryMillis = spot.startedAtMillis ?: nowMillis
    val breakdown = remember(entryMillis, nowMillis, tariffConfig) {
        TariffCalculator.calculate(
            entryTimeMillis = entryMillis,
            exitTimeMillis = nowMillis,
            gracePeriodMinutes = tariffConfig.gracePeriodMinutes,
            firstHourFee = tariffConfig.firstHourFee,
            hourlyFee = tariffConfig.hourlyFee,
            dailyCapFee = tariffConfig.dailyCapFee
        )
    }

    var driverName by remember(spot.spotNumber, spot.driverName) { mutableStateOf(spot.driverName) }
    var driverPhone by remember(spot.spotNumber, spot.driverPhone) { mutableStateOf(spot.driverPhone) }
    var notes by remember(spot.spotNumber, spot.notes) { mutableStateOf(spot.notes) }
    val hasEdits = driverName != spot.driverName ||
        driverPhone != spot.driverPhone ||
        notes != spot.notes

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IranianPlateBadge(
            platePart1 = spot.platePart1,
            plateLetter = spot.plateLetter,
            platePart2 = spot.platePart2,
            plateIranCode = spot.plateIranCode,
            fullPlateDisplay = spot.fullPlateDisplay,
            isCustomPlate = spot.isCustomPlate,
            compact = false,
            modifier = Modifier.fillMaxWidth()
        )

        // Live Tariff Breakdown Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "محاسبه لحظه‌ای هزینه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = parkingColors.occupiedContainer
                    ) {
                        Text(
                            text = PersianFormatters.formatDuration(breakdown.durationMinutes),
                            color = parkingColors.occupied,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                InfoRow("ساعت ورود", PersianFormatters.formatClockTime(entryMillis))
                if (breakdown.isWithinGracePeriod) {
                    InfoRow(
                        "وضعیت تعرفه",
                        "دوره ارفاق رایگان (${PersianFormatters.formatInt(tariffConfig.gracePeriodMinutes)} دقیقه)"
                    )
                } else {
                    if (breakdown.fullDays > 0) {
                        InfoRow(
                            "تعرفه روزانه (${PersianFormatters.formatLong(breakdown.fullDays)} شبانه‌روز)",
                            PersianFormatters.formatToman(breakdown.dailyFeeTotal)
                        )
                    }
                    if (breakdown.remainingHours > 0) {
                        InfoRow(
                            "تعرفه ساعتی (${PersianFormatters.formatLong(breakdown.remainingHours)} ساعت)",
                            PersianFormatters.formatToman(breakdown.hourlyFeeTotal)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مبلغ قابل پرداخت فعلی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = PersianFormatters.formatToman(breakdown.totalFee),
                        style = MaterialTheme.typography.headlineSmall,
                        color = parkingColors.available,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Editable contact / note fields
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = driverName,
                onValueChange = { driverName = it },
                label = { Text("نام راننده") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = driverPhone,
                onValueChange = { driverPhone = PersianFormatters.toEnglishDigits(it).take(11) },
                label = { Text("تلفن") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("یادداشت") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (hasEdits) {
            OutlinedButton(
                onClick = { onUpdateDetails(driverName, driverPhone, notes) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ذخیره تغییرات مشخصات")
            }
        }

        Button(
            onClick = onCheckout,
            colors = ButtonDefaults.buttonColors(containerColor = parkingColors.occupied),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("checkout_spot_button")
        ) {
            Icon(imageVector = Icons.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ثبت خروج و تسویه (${PersianFormatters.formatToman(breakdown.totalFee)})",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CheckoutReceiptDialog(
    receipt: CheckoutReceipt,
    onDismiss: () -> Unit
) {
    val parkingColors = LocalParkingColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(parkingColors.availableContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = parkingColors.available,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = "تسویه با موفقیت ثبت شد",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoRow("جایگاه", "شماره ${PersianFormatters.formatInt(receipt.spotNumber)}")
                InfoRow("پلاک خودرو", PersianFormatters.toPersianDigits(receipt.fullPlateDisplay))
                InfoRow("مدت توقف", PersianFormatters.formatDuration(receipt.breakdown.durationMinutes))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = parkingColors.available,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "مبلغ دریافتی",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = PersianFormatters.formatToman(receipt.breakdown.totalFee),
                        color = parkingColors.available,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_receipt_button")
            ) {
                Text("تایید")
            }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
