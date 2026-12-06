package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TariffConfigEntity
import com.example.domain.AppThemeMode
import com.example.domain.PersianFormatters
import com.example.domain.TariffCalculator
import com.example.ui.theme.LocalParkingColors

@Composable
fun SettingsScreen(
    tariffConfig: TariffConfigEntity,
    onSaveTariff: (
        graceMinutes: Int,
        firstHourFee: Long,
        hourlyFee: Long,
        dailyCapFee: Long,
        themeMode: AppThemeMode
    ) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parkingColors = LocalParkingColors.current
    var graceInput by remember(tariffConfig) {
        mutableStateOf(tariffConfig.gracePeriodMinutes.toString())
    }
    var firstHourInput by remember(tariffConfig) {
        mutableStateOf(tariffConfig.firstHourFee.toString())
    }
    var hourlyInput by remember(tariffConfig) {
        mutableStateOf(tariffConfig.hourlyFee.toString())
    }
    var dailyCapInput by remember(tariffConfig) {
        mutableStateOf(tariffConfig.dailyCapFee.toString())
    }
    var showClearDialog by remember { mutableStateOf(false) }

    val parsedGrace = graceInput.toIntOrNull()?.coerceAtLeast(0) ?: tariffConfig.gracePeriodMinutes
    val parsedFirst = firstHourInput.toLongOrNull()?.coerceAtLeast(0L) ?: tariffConfig.firstHourFee
    val parsedHourly = hourlyInput.toLongOrNull()?.coerceAtLeast(0L) ?: tariffConfig.hourlyFee
    val parsedDaily = dailyCapInput.toLongOrNull()?.coerceAtLeast(0L) ?: tariffConfig.dailyCapFee

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "تنظیمات و تعرفه‌ها",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "نرخ‌نامه پارکینگ و ظاهر برنامه اسی پارکی",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme Selector Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ظاهر و تم برنامه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    ThemeOptionRow(
                        title = "تیره صنعتی (پیش‌فرض)",
                        subtitle = "پس‌زمینه آسفالتی با کنتراست بالا برای شیفت روز و شب",
                        icon = Icons.Filled.DarkMode,
                        selected = tariffConfig.themeModeEnum == AppThemeMode.DARK,
                        onClick = { onThemeModeChange(AppThemeMode.DARK) },
                        modifier = Modifier.testTag("theme_option_dark")
                    )
                    ThemeOptionRow(
                        title = "هماهنگ با تنظیمات سیستم",
                        subtitle = "تغییر خودکار روشن و تیره بر اساس وضعیت گوشی",
                        icon = Icons.Filled.BrightnessAuto,
                        selected = tariffConfig.themeModeEnum == AppThemeMode.SYSTEM,
                        onClick = { onThemeModeChange(AppThemeMode.SYSTEM) },
                        modifier = Modifier.testTag("theme_option_system")
                    )
                    ThemeOptionRow(
                        title = "روشن پُرکنتراست",
                        subtitle = "مناسب محیط‌های پرنور و فضای باز",
                        icon = Icons.Filled.LightMode,
                        selected = tariffConfig.themeModeEnum == AppThemeMode.LIGHT,
                        onClick = { onThemeModeChange(AppThemeMode.LIGHT) },
                        modifier = Modifier.testTag("theme_option_light")
                    )
                }
            }
        }

        // Tariff Calculator Config Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تعرفه خودکار ساعتی و روزانه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = PersianFormatters.toPersianDigits(graceInput),
                        onValueChange = { raw ->
                            graceInput = PersianFormatters.toEnglishDigits(raw)
                                .filter { it.isDigit() }
                                .take(3)
                        },
                        label = { Text("زمان ارفاق رایگان (دقیقه)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tariff_grace_input")
                    )

                    OutlinedTextField(
                        value = PersianFormatters.toPersianDigits(firstHourInput),
                        onValueChange = { raw ->
                            firstHourInput = PersianFormatters.toEnglishDigits(raw)
                                .filter { it.isDigit() }
                                .take(8)
                        },
                        label = { Text("هزینه ورودی / ساعت اول (تومان)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tariff_first_hour_input")
                    )

                    OutlinedTextField(
                        value = PersianFormatters.toPersianDigits(hourlyInput),
                        onValueChange = { raw ->
                            hourlyInput = PersianFormatters.toEnglishDigits(raw)
                                .filter { it.isDigit() }
                                .take(8)
                        },
                        label = { Text("تعرفه هر ساعت اضافه (تومان)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tariff_hourly_input")
                    )

                    OutlinedTextField(
                        value = PersianFormatters.toPersianDigits(dailyCapInput),
                        onValueChange = { raw ->
                            dailyCapInput = PersianFormatters.toEnglishDigits(raw)
                                .filter { it.isDigit() }
                                .take(9)
                        },
                        label = { Text("سقف تعرفه روزانه ۲۴ ساعته (تومان)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tariff_daily_cap_input")
                    )

                    // Live Tariff Simulation Box
                    val sample2h = remember(parsedGrace, parsedFirst, parsedHourly, parsedDaily) {
                        TariffCalculator.calculate(0L, 120L * 60_000L, parsedGrace, parsedFirst, parsedHourly, parsedDaily).totalFee
                    }
                    val sample26h = remember(parsedGrace, parsedFirst, parsedHourly, parsedDaily) {
                        TariffCalculator.calculate(0L, 26L * 60L * 60_000L, parsedGrace, parsedFirst, parsedHourly, parsedDaily).totalFee
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = parkingColors.availableContainer,
                        border = BorderStroke(1.dp, parkingColors.availableBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "پیش‌نمایش محاسبه با نرخ جدید:",
                                style = MaterialTheme.typography.labelMedium,
                                color = parkingColors.available,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• توقف ۲ ساعته: ${PersianFormatters.formatToman(sample2h)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• توقف ۲۶ ساعته (۱ روز + ۲ ساعت): ${PersianFormatters.formatToman(sample26h)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveTariff(
                                parsedGrace,
                                parsedFirst,
                                parsedHourly,
                                parsedDaily,
                                tariffConfig.themeModeEnum
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_tariff_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ذخیره نرخ‌های تعرفه", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Local Data Management Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "حافظه و اطلاعات آفلاین",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "تمامی اطلاعات ۳۰ جایگاه، پلاک خودروها، تعرفه‌ها و گزارش‌های روزانه به صورت امن در حافظه داخلی خود برنامه ذخیره می‌شوند و نیازی به اینترنت ندارند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = parkingColors.occupied
                        ),
                        border = BorderStroke(1.dp, parkingColors.occupied.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_history_button")
                    ) {
                        Icon(imageVector = Icons.Filled.DeleteOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("پاک‌سازی تاریخچه ترددهای تسویه‌شده")
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("پاک‌سازی تاریخچه؟") },
            text = {
                Text("گزارش ترددهای تسویه‌شده و لغوشده قبلی حذف می‌شوند. وضعیت ۳۰ جایگاه فعال و خودروهای پارک‌شده فعلی بدون تغییر باقی می‌مانند.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = parkingColors.occupied)
                ) {
                    Text("حذف تاریخچه")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun ThemeOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            RadioButton(selected = selected, onClick = onClick)
        }
    }
}
