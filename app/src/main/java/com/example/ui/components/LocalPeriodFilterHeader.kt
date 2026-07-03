package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.Helpers
import java.util.Calendar

@Composable
fun LocalPeriodFilterHeader(
    selectedPeriod: String,
    onPeriodSelected: (String) -> Unit,
    customValue: String,
    onCustomValueChange: (String) -> Unit,
    customType: String,
    onCustomTypeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PalBlackLight),
        modifier = modifier
            .fillMaxWidth()
            .testTag("local_filter_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Title Row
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
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = PalGreenLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "نظام تصفية الفترة الزمنية ⏳",
                        color = PalWhitePure,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                val periodLabel = when (selectedPeriod) {
                    "الكل" -> "جميع السجلات"
                    "أسبوعي" -> "الأسبوع الحالي"
                    "شهري" -> "الشهر الحالي"
                    "سنوي" -> "السنة الحالية"
                    "تقويم مخصص" -> Helpers.formatCustomPeriodToArabic(customType, customValue)
                    else -> selectedPeriod
                }

                Text(
                    text = periodLabel,
                    color = PalGoldCalligraphy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(PalBlackDark, RoundedCornerShape(6.dp))
                        .border(BorderStroke(0.5.dp, PalBlackLight), RoundedCornerShape(6.dp))
                        .clickable { isExpanded = !isExpanded }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Expanded Selector Controls
            AnimatedVisibility(
                visible = isExpanded || selectedPeriod == "تقويم مخصص",
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Divider(color = PalBlackLight, thickness = 0.5.dp)

                    // Period Choice Chips
                    val periods = listOf("الكل", "أسبوعي", "شهري", "سنوي", "تقويم مخصص")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        periods.forEach { period ->
                            val isSel = selectedPeriod == period
                            val bg = if (isSel) PalGreenNormal else PalBlackLight
                            val fg = if (isSel) Color.White else Color.Gray
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable {
                                        val defaultVal = if (period == "تقويم مخصص") {
                                            if (customValue.isEmpty()) "${Helpers.getCurrentDate()}|${Helpers.getCurrentDate()}" else customValue
                                        } else ""
                                        onPeriodSelected(period)
                                        if (defaultVal.isNotEmpty()) {
                                            onCustomValueChange(defaultVal)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (period) {
                                        "الكل" -> "الكل"
                                        "أسبوعي" -> "أسبوعي"
                                        "شهري" -> "شهري"
                                        "سنوي" -> "سنوي"
                                        "تقويم مخصص" -> "تقويم مخصص"
                                        else -> period
                                    },
                                    color = fg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (selectedPeriod == "تقويم مخصص") {
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        // Parse range or single date
                        val initStartDay: String
                        val initEndDay: String
                        if (customValue.contains("|")) {
                            val parts = customValue.split("|")
                            initStartDay = parts.getOrElse(0) { Helpers.getCurrentDate() }
                            initEndDay = parts.getOrElse(1) { Helpers.getCurrentDate() }
                        } else {
                            initStartDay = customValue.ifEmpty { Helpers.getCurrentDate() }
                            initEndDay = customValue.ifEmpty { Helpers.getCurrentDate() }
                        }

                        var selectedDayStart by remember(customValue) { mutableStateOf(initStartDay) }
                        var selectedDayEnd by remember(customValue) { mutableStateOf(initEndDay) }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Start Date
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("من تاريخ (السنة-الشهر-اليوم):", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            try {
                                                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                val date = sdf.parse(selectedDayStart) ?: java.util.Date()
                                                val cal = Calendar.getInstance()
                                                cal.time = date
                                                cal.add(Calendar.DAY_OF_YEAR, -1)
                                                selectedDayStart = sdf.format(cal.time)
                                                onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                            } catch (e: Exception) {}
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.ChevronRight, contentDescription = "السابق", tint = PalGreenLight)
                                    }

                                    OutlinedTextField(
                                        value = selectedDayStart,
                                        onValueChange = {
                                            selectedDayStart = it
                                            if (it.length == 10) {
                                                onCustomValueChange("$it|$selectedDayEnd")
                                            }
                                        },
                                        placeholder = { Text("yyyy-MM-dd", color = PalWhiteMuted) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PalGreenLight,
                                            unfocusedBorderColor = PalBlackLight,
                                            focusedTextColor = PalWhitePure,
                                            unfocusedTextColor = PalWhiteSoft,
                                            focusedContainerColor = PalBlackDark,
                                            unfocusedContainerColor = PalBlackDark
                                        ),
                                        textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(6.dp)
                                    )

                                    IconButton(
                                        onClick = {
                                            try {
                                                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                val date = sdf.parse(selectedDayStart) ?: java.util.Date()
                                                val cal = Calendar.getInstance()
                                                cal.time = date
                                                cal.add(Calendar.DAY_OF_YEAR, 1)
                                                selectedDayStart = sdf.format(cal.time)
                                                onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                            } catch (e: Exception) {}
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.ChevronLeft, contentDescription = "التالي", tint = PalGreenLight)
                                    }
                                }
                            }

                            // End Date
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("إلى تاريخ (السنة-الشهر-اليوم):", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            try {
                                                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                val date = sdf.parse(selectedDayEnd) ?: java.util.Date()
                                                val cal = Calendar.getInstance()
                                                cal.time = date
                                                cal.add(Calendar.DAY_OF_YEAR, -1)
                                                selectedDayEnd = sdf.format(cal.time)
                                                onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                            } catch (e: Exception) {}
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.ChevronRight, contentDescription = "السابق", tint = PalGreenLight)
                                    }

                                    OutlinedTextField(
                                        value = selectedDayEnd,
                                        onValueChange = {
                                            selectedDayEnd = it
                                            if (it.length == 10) {
                                                onCustomValueChange("$selectedDayStart|$it")
                                            }
                                        },
                                        placeholder = { Text("yyyy-MM-dd", color = PalWhiteMuted) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PalGreenLight,
                                            unfocusedBorderColor = PalBlackLight,
                                            focusedTextColor = PalWhitePure,
                                            unfocusedTextColor = PalWhiteSoft,
                                            focusedContainerColor = PalBlackDark,
                                            unfocusedContainerColor = PalBlackDark
                                        ),
                                        textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(6.dp)
                                    )

                                    IconButton(
                                        onClick = {
                                            try {
                                                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                val date = sdf.parse(selectedDayEnd) ?: java.util.Date()
                                                val cal = Calendar.getInstance()
                                                cal.time = date
                                                cal.add(Calendar.DAY_OF_YEAR, 1)
                                                selectedDayEnd = sdf.format(cal.time)
                                                onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                            } catch (e: Exception) {}
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.ChevronLeft, contentDescription = "التالي", tint = PalGreenLight)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
