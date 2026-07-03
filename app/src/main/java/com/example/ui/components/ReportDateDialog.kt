package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.Helpers
import java.util.Calendar

@Composable
fun ReportDateDialog(
    currentDate: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reportDate by remember { mutableStateOf(currentDate) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "تعيين تاريخ وطباعة التقرير 📅",
                color = PalWhitePure,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "قم بتعيين أو كتابة التاريخ والوقت المراد إثباته وطباعته على المستند أو كشف التقرير بالكامل وبشكل صحيح (يمكنك كتابة أي تاريخ أو فترة مخصصة):",
                    color = PalWhiteMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = reportDate,
                    onValueChange = { reportDate = it },
                    label = { Text("تاريخ وطباعة التقرير والعمليات", color = PalWhiteMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PalGreenLight,
                        unfocusedBorderColor = PalBlackLight,
                        focusedTextColor = PalWhitePure,
                        unfocusedTextColor = PalWhiteSoft,
                        focusedContainerColor = PalBlackDark,
                        unfocusedContainerColor = PalBlackDark
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PalGreenLight)
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reportDate) },
                colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
            ) {
                Text("تأكيد واعتماد التاريخ", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = Color.Gray)
            }
        },
        containerColor = PalBlackNormal,
        shape = RoundedCornerShape(12.dp)
    )
}

/**
 * A beautiful, highly-interactive unified report period and date picker selector component.
 * Supports: Specific Date (تحديد تاريخ), Specific Month (اختيار شهر), and Specific Year (اختيار سنة).
 */
@Composable
fun UnifiedPeriodSelector(
    modifier: Modifier = Modifier,
    initialType: String = "يوم", // "يوم", "شهر", "سنة"
    initialValue: String = Helpers.getCurrentDate(), // e.g. "2026-06-01" or "2026-06-01|2026-06-30"
    onPeriodChanged: (type: String, formattedValue: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(initialType) } // "يوم", "شهر", "سنة"
    
    // Parse range or single date
    val initStartDay: String
    val initEndDay: String
    if (initialValue.contains("|")) {
        val parts = initialValue.split("|")
        initStartDay = parts.getOrElse(0) { Helpers.getCurrentDate() }
        initEndDay = parts.getOrElse(1) { Helpers.getCurrentDate() }
    } else {
        initStartDay = initialValue.ifEmpty { Helpers.getCurrentDate() }
        initEndDay = initialValue.ifEmpty { Helpers.getCurrentDate() }
    }
    
    var selectedDayStart by remember { mutableStateOf(initStartDay) }
    var selectedDayEnd by remember { mutableStateOf(initEndDay) }
    
    // Month Selection State ("2026-06")
    val defaultMonth = if (initialValue.length >= 7 && !initialValue.contains("|")) initialValue.substring(5, 7) else "06"
    val defaultYear = if (initialValue.length >= 4) {
        if (initialValue.contains("|")) {
            initialValue.split("|")[0].substring(0, 4)
        } else {
            initialValue.substring(0, 4)
        }
    } else "2026"
    
    var selectedMonth by remember { mutableStateOf(defaultMonth) }
    var selectedYearForMonth by remember { mutableStateOf(defaultYear) }
    // Year Selection State ("2026")
    var selectedYearOnly by remember { mutableStateOf(defaultYear) }

    // Broadcaster
    val triggerChange = {
        val finalVal = when (selectedType) {
            "يوم" -> "$selectedDayStart|$selectedDayEnd"
            "شهر" -> "$selectedYearForMonth-$selectedMonth"
            "سنة" -> selectedYearOnly
            else -> "$selectedDayStart|$selectedDayEnd"
        }
        onPeriodChanged(selectedType, finalVal)
    }

    LaunchedEffect(selectedType, selectedDayStart, selectedDayEnd, selectedMonth, selectedYearForMonth, selectedYearOnly) {
        triggerChange()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PalBlackDark)
            .border(BorderStroke(1.dp, PalBlackLight), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "تصفية الفترات وتقويم الجرائد 📆",
            color = PalWhitePure,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Right
        )

        // Triple Segmented Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("يوم", "شهر", "سنة").forEach { type ->
                val isSel = selectedType == type
                val label = when (type) {
                    "يوم" -> "تقويم مخصص (من-إلى)"
                    "شهر" -> "حساب شهر محدد"
                    "سنة" -> "حساب سنة كاملة"
                    else -> type
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSel) PalGreenNormal else PalBlackLight)
                        .clickable { selectedType = type }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSel) Color.White else Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Divider(color = PalBlackLight, thickness = 0.5.dp)

        // Sub-interfaces based on selection
        when (selectedType) {
            "يوم" -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Start Date
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("من تاريخ (السنة-الشهر-اليوم):", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(onClick = {
                                try {
                                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                    val date = sdf.parse(selectedDayStart) ?: java.util.Date()
                                    val cal = Calendar.getInstance()
                                    cal.time = date
                                    cal.add(Calendar.DAY_OF_YEAR, -1)
                                    selectedDayStart = sdf.format(cal.time)
                                } catch (e: Exception) {}
                            }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "السابق", tint = PalGreenLight)
                            }

                            OutlinedTextField(
                                value = selectedDayStart,
                                onValueChange = { selectedDayStart = it },
                                placeholder = { Text("yyyy-MM-dd", color = PalWhiteMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PalGreenLight,
                                    unfocusedBorderColor = PalBlackLight,
                                    focusedTextColor = PalWhitePure,
                                    unfocusedTextColor = PalWhiteSoft
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp)
                            )

                            IconButton(onClick = {
                                try {
                                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                    val date = sdf.parse(selectedDayStart) ?: java.util.Date()
                                    val cal = Calendar.getInstance()
                                    cal.time = date
                                    cal.add(Calendar.DAY_OF_YEAR, 1)
                                    selectedDayStart = sdf.format(cal.time)
                                } catch (e: Exception) {}
                            }) {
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
                            IconButton(onClick = {
                                try {
                                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                    val date = sdf.parse(selectedDayEnd) ?: java.util.Date()
                                    val cal = Calendar.getInstance()
                                    cal.time = date
                                    cal.add(Calendar.DAY_OF_YEAR, -1)
                                    selectedDayEnd = sdf.format(cal.time)
                                } catch (e: Exception) {}
                            }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "السابق", tint = PalGreenLight)
                            }

                            OutlinedTextField(
                                value = selectedDayEnd,
                                onValueChange = { selectedDayEnd = it },
                                placeholder = { Text("yyyy-MM-dd", color = PalWhiteMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PalGreenLight,
                                    unfocusedBorderColor = PalBlackLight,
                                    focusedTextColor = PalWhitePure,
                                    unfocusedTextColor = PalWhiteSoft
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp)
                            )

                            IconButton(onClick = {
                                try {
                                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                    val date = sdf.parse(selectedDayEnd) ?: java.util.Date()
                                    val cal = Calendar.getInstance()
                                    cal.time = date
                                    cal.add(Calendar.DAY_OF_YEAR, 1)
                                    selectedDayEnd = sdf.format(cal.time)
                                } catch (e: Exception) {}
                            }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "التالي", tint = PalGreenLight)
                            }
                        }
                    }
                }
            }
            "شهر" -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val arabicMonths = arrayOf(
                        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
                    )
                    Text("اختر الشهر العربي:", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                    
                    // Horizontal scroll list of Arabic Month Names
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        arabicMonths.forEachIndexed { index, mName ->
                            val mVal = (index + 1).toString().padStart(2, '0')
                            val isSel = selectedMonth == mVal
                            val bg = if (isSel) PalGreenNormal else PalBlackLight
                            val fg = if (isSel) Color.White else Color.Gray
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable { selectedMonth = mVal }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$mName (${index + 1})",
                                    color = fg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text("تعيين السنة للبحث:", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Year decrement
                        IconButton(onClick = {
                            val cur = selectedYearForMonth.toIntOrNull() ?: 2026
                            selectedYearForMonth = (cur - 1).toString()
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "السنة السابقة", tint = PalGreenLight)
                        }

                        // Year Selector text field
                        OutlinedTextField(
                            value = selectedYearForMonth,
                            onValueChange = { selectedYearForMonth = it.take(4).filter { c -> c.isDigit() } },
                            label = { Text("السنة", color = PalWhiteMuted, fontSize = 9.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PalGreenLight,
                                unfocusedBorderColor = PalBlackLight,
                                focusedTextColor = PalWhitePure,
                                unfocusedTextColor = PalWhiteSoft
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(6.dp)
                        )

                        // Year increment
                        IconButton(onClick = {
                            val cur = selectedYearForMonth.toIntOrNull() ?: 2026
                            selectedYearForMonth = (cur + 1).toString()
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "السنة التالية", tint = PalGreenLight)
                        }
                    }
                }
            }
            "سنة" -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("تعيين السنة (مثال: 2026):", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = {
                            val cur = selectedYearOnly.toIntOrNull() ?: 2026
                            selectedYearOnly = (cur - 1).toString()
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "السنة السابقة", tint = PalGreenLight)
                        }

                        OutlinedTextField(
                            value = selectedYearOnly,
                            onValueChange = { selectedYearOnly = it.take(4).filter { c -> c.isDigit() } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PalGreenLight,
                                unfocusedBorderColor = PalBlackLight,
                                focusedTextColor = PalWhitePure,
                                unfocusedTextColor = PalWhiteSoft
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        )

                        IconButton(onClick = {
                            val cur = selectedYearOnly.toIntOrNull() ?: 2026
                            selectedYearOnly = (cur + 1).toString()
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "السنة التالية", tint = PalGreenLight)
                        }
                    }
                }
            }
        }
    }
}
