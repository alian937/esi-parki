package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PersianFormatters
import com.example.domain.PlateInput
import com.example.ui.theme.LocalParkingColors

@Composable
fun IranianPlateBadge(
    platePart1: String,
    plateLetter: String,
    platePart2: String,
    plateIranCode: String,
    fullPlateDisplay: String,
    isCustomPlate: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val parkingColors = LocalParkingColors.current

    if (isCustomPlate || platePart1.isBlank() || platePart2.isBlank()) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(6.dp),
            color = parkingColors.plateBackground,
            border = BorderStroke(1.dp, parkingColors.plateBorder)
        ) {
            Text(
                text = PersianFormatters.toPersianDigits(fullPlateDisplay),
                color = parkingColors.plateText,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    horizontal = if (compact) 6.dp else 10.dp,
                    vertical = if (compact) 3.dp else 6.dp
                )
            )
        }
        return
    }

    val height = if (compact) 26.dp else 44.dp
    val fontSize = if (compact) 11.sp else 18.sp
    val iranLabelSize = if (compact) 7.sp else 10.sp
    val stripeWidth = if (compact) 10.dp else 18.dp

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .height(height)
                .clip(RoundedCornerShape(if (compact) 5.dp else 8.dp))
                .background(parkingColors.plateBackground)
                .border(
                    width = if (compact) 1.dp else 1.5.dp,
                    color = parkingColors.plateBorder,
                    shape = RoundedCornerShape(if (compact) 5.dp else 8.dp)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Blue I.R. Band
            Box(
                modifier = Modifier
                    .width(stripeWidth)
                    .fillMaxHeight()
                    .background(parkingColors.plateBlueStripe),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(stripeWidth * 0.6f)
                            .height(if (compact) 2.dp else 3.dp)
                            .background(Color(0xFF16A34A))
                    )
                    Box(
                        modifier = Modifier
                            .width(stripeWidth * 0.6f)
                            .height(if (compact) 2.dp else 3.dp)
                            .background(Color.White)
                    )
                    Box(
                        modifier = Modifier
                            .width(stripeWidth * 0.6f)
                            .height(if (compact) 2.dp else 3.dp)
                            .background(Color(0xFFDC2626))
                    )
                    if (!compact) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "IR",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Main plate section: 12 ب 345
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = if (compact) 4.dp else 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PersianFormatters.toPersianDigits(platePart1),
                    color = parkingColors.plateText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = plateLetter,
                    color = parkingColors.plateText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = PersianFormatters.toPersianDigits(platePart2),
                    color = parkingColors.plateText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            // Divider before Iran code
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(parkingColors.plateBorder.copy(alpha = 0.5f))
            )

            // Right Iran code section
            Column(
                modifier = Modifier.padding(horizontal = if (compact) 4.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "ایران",
                    color = parkingColors.plateText.copy(alpha = 0.75f),
                    fontSize = iranLabelSize,
                    lineHeight = iranLabelSize
                )
                Text(
                    text = PersianFormatters.toPersianDigits(plateIranCode),
                    color = parkingColors.plateText,
                    fontSize = if (compact) 10.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = if (compact) 11.sp else 16.sp
                )
            }
        }
    }
}

@Composable
fun IranianPlateInputEditor(
    value: PlateInput,
    onValueChange: (PlateInput) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLetterPicker by remember { mutableStateOf(false) }
    val parkingColors = LocalParkingColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !value.isCustom,
                onClick = { onValueChange(value.copy(isCustom = false)) },
                label = { Text("پلاک استاندارد ایران") },
                modifier = Modifier.testTag("plate_mode_standard")
            )
            FilterChip(
                selected = value.isCustom,
                onClick = { onValueChange(value.copy(isCustom = true)) },
                label = { Text("موتور / پلاک آزاد") },
                modifier = Modifier.testTag("plate_mode_custom")
            )
        }

        if (value.isCustom) {
            OutlinedTextField(
                value = value.customText,
                onValueChange = { onValueChange(value.copy(customText = it)) },
                label = { Text("شماره پلاک یا شناسه خودرو") },
                placeholder = { Text("مثلاً ۱۲۳-۴۵۶۷۸ یا کد موقت") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plate_custom_input")
            )
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(parkingColors.plateBackground)
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Blue IR strip
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .fillMaxHeight()
                            .background(parkingColors.plateBlueStripe),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(3.dp)
                                    .background(Color(0xFF16A34A))
                            )
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(3.dp)
                                    .background(Color.White)
                            )
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(3.dp)
                                    .background(Color(0xFFDC2626))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "I.R.",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // 2-digit Part 1
                    PlateDigitField(
                        value = value.part1,
                        placeholder = "۱۲",
                        maxLength = 2,
                        onValueChange = { digits ->
                            onValueChange(value.copy(part1 = digits))
                        },
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("plate_part1_input")
                    )

                    // Letter Selector Button
                    Surface(
                        onClick = { showLetterPicker = true },
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = 52.dp, height = 46.dp)
                            .testTag("plate_letter_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = value.letter,
                                color = parkingColors.plateText,
                                fontSize = if (value.letter.length > 2) 11.sp else 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    // 3-digit Part 2
                    PlateDigitField(
                        value = value.part2,
                        placeholder = "۳۴۵",
                        maxLength = 3,
                        onValueChange = { digits ->
                            onValueChange(value.copy(part2 = digits))
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("plate_part2_input")
                    )

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(parkingColors.plateBorder.copy(alpha = 0.6f))
                    )

                    // 2-digit Iran Code
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "ایران",
                            color = parkingColors.plateText.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        PlateDigitField(
                            value = value.iranCode,
                            placeholder = "۱۱",
                            maxLength = 2,
                            onValueChange = { digits ->
                                onValueChange(value.copy(iranCode = digits))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("plate_iran_input")
                        )
                    }
                }
            }
        }
    }

    if (showLetterPicker) {
        AlertDialog(
            onDismissRequest = { showLetterPicker = false },
            title = { Text("انتخاب حرف پلاک") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(280.dp)
                ) {
                    items(PersianFormatters.iranianPlateLetters) { letter ->
                        val isSelected = letter == value.letter
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onValueChange(value.copy(letter = letter))
                                    showLetterPicker = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    fontSize = if (letter.length > 2) 11.sp else 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLetterPicker = false }) {
                    Text("بستن")
                }
            }
        )
    }
}

@Composable
private fun PlateDigitField(
    value: String,
    placeholder: String,
    maxLength: Int,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val parkingColors = LocalParkingColors.current
    val displayValue = PersianFormatters.toPersianDigits(value)

    Box(
        modifier = modifier.padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (displayValue.isEmpty()) {
            Text(
                text = placeholder,
                color = Color(0xFF94A3B8),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        BasicTextField(
            value = displayValue,
            onValueChange = { raw ->
                val englishDigits = PersianFormatters.toEnglishDigits(raw)
                    .filter { it.isDigit() }
                    .take(maxLength)
                onValueChange(englishDigits)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            textStyle = TextStyle(
                color = parkingColors.plateText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
