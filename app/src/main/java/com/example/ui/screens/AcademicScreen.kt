package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AnsFormatters
import com.example.data.AnsSchoolCatalog
import com.example.data.AttendanceRecord
import com.example.data.DailyReport
import com.example.data.Student
import com.example.data.TahfidzRecord
import com.example.ui.components.AnsEmptyState
import com.example.ui.components.GradientBanner
import com.example.ui.components.MetricSummaryCard
import com.example.ui.components.StatusBadge

@Composable
fun AcademicScreen(
    initialTab: Int = 0,
    students: List<Student>,
    selectedStudent: Student?,
    attendance: List<AttendanceRecord>,
    tahfidz: List<TahfidzRecord>,
    dailyReports: List<DailyReport>,
    onAddAttendance: (AttendanceRecord) -> Unit,
    onDeleteAttendance: (String) -> Unit,
    onAddTahfidz: (TahfidzRecord) -> Unit,
    onDeleteTahfidz: (String) -> Unit,
    onAddDailyReport: (DailyReport) -> Unit,
    onDeleteDailyReport: (String) -> Unit,
    onNeedStudentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showAddDialog by remember { mutableStateOf(false) }
    val tabs = listOf("Absensi", "Tahfidz", "Daily PAUD")

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("academic_tab_$index")
                    )
                }
            }

            when (selectedTab) {
                0 -> AttendanceTabContent(
                    records = if (selectedStudent != null) attendance.filter { it.studentId == selectedStudent.id } else attendance,
                    onDelete = onDeleteAttendance,
                    onAddClick = { if (students.isEmpty()) onNeedStudentClick() else showAddDialog = true }
                )
                1 -> TahfidzTabContent(
                    records = if (selectedStudent != null) tahfidz.filter { it.studentId == selectedStudent.id } else tahfidz,
                    onDelete = onDeleteTahfidz,
                    onAddClick = { if (students.isEmpty()) onNeedStudentClick() else showAddDialog = true }
                )
                2 -> DailyReportTabContent(
                    reports = if (selectedStudent != null) dailyReports.filter { it.studentId == selectedStudent.id } else dailyReports,
                    onDelete = onDeleteDailyReport,
                    onAddClick = { if (students.isEmpty()) onNeedStudentClick() else showAddDialog = true }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                if (students.isEmpty()) onNeedStudentClick() else showAddDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 92.dp)
                .testTag("academic_add_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah catatan")
        }
    }

    if (showAddDialog && students.isNotEmpty()) {
        val defaultStudent = selectedStudent ?: students.first()
        when (selectedTab) {
            0 -> AddAttendanceDialog(
                student = defaultStudent,
                onDismiss = { showAddDialog = false },
                onSave = { rec -> onAddAttendance(rec); showAddDialog = false }
            )
            1 -> AddTahfidzDialog(
                student = defaultStudent,
                onDismiss = { showAddDialog = false },
                onSave = { rec -> onAddTahfidz(rec); showAddDialog = false }
            )
            2 -> AddDailyReportDialog(
                student = defaultStudent,
                onDismiss = { showAddDialog = false },
                onSave = { rep -> onAddDailyReport(rep); showAddDialog = false }
            )
        }
    }
}

@Composable
private fun AttendanceTabContent(
    records: List<AttendanceRecord>,
    onDelete: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val monthKey = AnsFormatters.currentMonthKey()
    val monthly = records.filter { it.monthKey == monthKey }
    val hadir = monthly.count { it.status == "hadir" }
    val izin = monthly.count { it.status == "izin" }
    val sakit = monthly.count { it.status == "sakit" }
    val alfa = monthly.count { it.status == "alfa" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientBanner(
                title = "Rekap ${AnsFormatters.currentMonthLabel()}",
                subtitle = "Total keterlambatan: ${monthly.count { it.lateMinutes > 0 }} kali • Notifikasi terkirim ke orang tua.",
                badgeText = "ABSENSI DIGITAL",
                colors = listOf(Color(0xFF0B7DC2), Color(0xFF2896D3))
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricSummaryCard("Hadir", "$hadir", Icons.Filled.CheckCircle, Color(0xFF2E7D32), Color(0xFFE2F3DC), Modifier.weight(1f))
                MetricSummaryCard("Izin", "$izin", Icons.Filled.Schedule, Color(0xFF0B7DC2), Color(0xFFDDF1FC), Modifier.weight(1f))
                MetricSummaryCard("Sakit", "$sakit", Icons.Filled.Mood, Color(0xFFB47800), Color(0xFFFFF5CE), Modifier.weight(1f))
                MetricSummaryCard("Alfa", "$alfa", Icons.Filled.Schedule, Color(0xFFD9382E), Color(0xFFFFE5E3), Modifier.weight(1f))
            }
        }
        if (records.isEmpty()) {
            item {
                AnsEmptyState(
                    icon = Icons.Filled.CheckCircle,
                    title = "Belum Ada Catatan Absensi",
                    description = "Catat kehadiran, keterlambatan, izin, sakit, atau alfa beserta jam datang & pulang.",
                    actionLabel = "Catat Absensi",
                    onAction = onAddClick
                )
            }
        } else {
            items(records, key = { it.id }) { item ->
                val (bg, fg) = when (item.status) {
                    "hadir" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                    "izin" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                    "sakit" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(item.dateStr, style = MaterialTheme.typography.titleSmall)
                                StatusBadge(AnsFormatters.statusAttendanceLabel(item.status), bg, fg)
                                if (item.lateMinutes > 0) {
                                    StatusBadge("+${item.lateMinutes} mnt", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                                }
                            }
                            Text(
                                text = "${item.studentName} • Datang ${item.checkInTime.ifBlank { "-" }} • Pulang ${item.checkOutTime.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.note.isNotBlank()) {
                                Text(item.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        IconButton(onClick = { onDelete(item.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Hapus absensi", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TahfidzTabContent(
    records: List<TahfidzRecord>,
    onDelete: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val avgProgress = if (records.isEmpty()) 0 else records.map { it.progressPercent }.average().toInt()
    val hafalanCount = records.count { it.recordType == "hafalan" }
    val murojaahCount = records.count { it.recordType == "murojaah" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientBanner(
                title = "Progres Juz 30: $avgProgress%",
                subtitle = "$hafalanCount Hafalan Baru • $murojaahCount Murojaah tercatat.",
                badgeText = "MONITORING TAHFIDZ",
                colors = listOf(Color(0xFF336B27), Color(0xFF4E9A3E))
            )
        }
        if (records.isEmpty()) {
            item {
                AnsEmptyState(
                    icon = Icons.Filled.AutoStories,
                    title = "Belum Ada Setoran Tahfidz",
                    description = "Pantau hafalan surah, ayat, murojaah, dan penilaian Al-Qur'an ananda setiap hari.",
                    actionLabel = "Catat Setoran",
                    onAction = onAddClick
                )
            }
        } else {
            items(records, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "QS. ${item.surahName} (Ayat ${item.ayatRange})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${item.studentName} • ${item.dateStr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDelete(item.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus tahfidz", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(
                                text = if (item.recordType == "murojaah") "Murojaah" else "Hafalan Baru",
                                containerColor = if (item.recordType == "murojaah") MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (item.recordType == "murojaah") MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            StatusBadge(
                                text = AnsFormatters.tahfidzQualityLabel(item.quality),
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Capaian", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${item.progressPercent}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            LinearProgressIndicator(
                                progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        }
                        if (item.teacherNote.isNotBlank()) {
                            Text("Catatan: ${item.teacherNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReportTabContent(
    reports: List<DailyReport>,
    onDelete: (String) -> Unit,
    onAddClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientBanner(
                title = "Laporan Harian PAUD",
                subtitle = "Pantau makan, tidur siang, toilet training, aktivitas sentra, dan suasana hati anak.",
                badgeText = "DAILY REPORT PAUD",
                colors = listOf(Color(0xFFD99A00), Color(0xFFE57A00))
            )
        }
        if (reports.isEmpty()) {
            item {
                AnsEmptyState(
                    icon = Icons.Filled.ChildCare,
                    title = "Belum Ada Daily Report",
                    description = "Tambahkan laporan harian PAUD mengenai pola makan, tidur, toilet training, dan kegiatan ananda.",
                    actionLabel = "Buat Daily Report",
                    onAction = onAddClick
                )
            }
        } else {
            items(reports, key = { it.id }) { report ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(report.studentName, style = MaterialTheme.typography.titleMedium)
                                Text(report.dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(
                                    text = "Mood: ${AnsFormatters.moodLabel(report.mood)}",
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                IconButton(onClick = { onDelete(report.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus laporan", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DailyPillInfo(Icons.Filled.Restaurant, "Makan", AnsFormatters.mealStatusLabel(report.mealStatus), Modifier.weight(1f))
                            DailyPillInfo(Icons.Filled.Hotel, "Tidur", AnsFormatters.napQualityLabel(report.napQuality), Modifier.weight(1f))
                            DailyPillInfo(Icons.Filled.Wc, "Toilet", AnsFormatters.toiletTrainingLabel(report.toiletTraining), Modifier.weight(1f))
                        }
                        if (report.mealMenu.isNotBlank() || report.napDuration.isNotBlank()) {
                            Text(
                                text = "Menu: ${report.mealMenu.ifBlank { "-" }} • Durasi tidur: ${report.napDuration.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Kegiatan: ${report.activitySummary}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        if (report.teacherNote.isNotBlank()) {
                            Text("Catatan Guru: ${report.teacherNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyPillInfo(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
    }
}

@Composable
private fun AddAttendanceDialog(
    student: Student,
    onDismiss: () -> Unit,
    onSave: (AttendanceRecord) -> Unit
) {
    var status by remember { mutableStateOf("hadir") }
    var dateStr by remember { mutableStateOf(AnsFormatters.todayDateStr()) }
    var checkIn by remember { mutableStateOf("07:15") }
    var checkOut by remember { mutableStateOf("14:30") }
    var lateMin by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Absensi Digital", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Siswa: ${student.fullName}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("hadir", "izin", "sakit", "alfa").forEach { code ->
                        FilterChip(
                            selected = status == code,
                            onClick = { status = code },
                            label = { Text(AnsFormatters.statusAttendanceLabel(code)) }
                        )
                    }
                }
                OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = checkIn, onValueChange = { checkIn = it }, label = { Text("Datang") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = checkOut, onValueChange = { checkOut = it }, label = { Text("Pulang") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = lateMin,
                    onValueChange = { lateMin = it.filter(Char::isDigit) },
                    label = { Text("Keterlambatan (menit)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    AttendanceRecord(
                        userId = student.userId,
                        studentId = student.id,
                        studentName = student.fullName,
                        branchId = student.branchId,
                        className = student.className,
                        dateStr = dateStr,
                        monthKey = if (dateStr.length >= 7) dateStr.substring(0, 7) else AnsFormatters.currentMonthKey(),
                        status = status,
                        checkInTime = checkIn,
                        checkOutTime = checkOut,
                        lateMinutes = lateMin.toLongOrNull() ?: 0L,
                        note = note
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTahfidzDialog(
    student: Student,
    onDismiss: () -> Unit,
    onSave: (TahfidzRecord) -> Unit
) {
    var surah by remember { mutableStateOf("An-Naba'") }
    var expanded by remember { mutableStateOf(false) }
    var ayat by remember { mutableStateOf("1-10") }
    var recType by remember { mutableStateOf("hafalan") }
    var quality by remember { mutableStateOf("mumtaz") }
    var progress by remember { mutableFloatStateOf(60f) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Monitoring Tahfidz", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Siswa: ${student.fullName}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = surah,
                        onValueChange = { surah = it },
                        label = { Text("Surah (Juz 30)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        AnsSchoolCatalog.surahJuz30.forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = { surah = s; expanded = false })
                        }
                    }
                }
                OutlinedTextField(value = ayat, onValueChange = { ayat = it }, label = { Text("Rentang Ayat (mis. 1-10)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = recType == "hafalan", onClick = { recType = "hafalan" }, label = { Text("Hafalan Baru") })
                    FilterChip(selected = recType == "murojaah", onClick = { recType = "murojaah" }, label = { Text("Murojaah") })
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("mumtaz" to "Mumtaz", "jayyid_jiddan" to "Jayyid Jiddan", "jayyid" to "Jayyid", "perlu_bimbingan" to "Bimbingan").forEach { (code, label) ->
                        FilterChip(selected = quality == code, onClick = { quality = code }, label = { Text(label) })
                    }
                }
                Text("Progres Hafalan: ${progress.toInt()}%", style = MaterialTheme.typography.labelMedium)
                Slider(value = progress, onValueChange = { progress = it }, valueRange = 0f..100f)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Ustadz/Ustadzah") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    TahfidzRecord(
                        userId = student.userId,
                        studentId = student.id,
                        studentName = student.fullName,
                        branchId = student.branchId,
                        surahName = surah.ifBlank { "Al-Fatihah" },
                        ayatRange = ayat.ifBlank { "1-7" },
                        recordType = recType,
                        quality = quality,
                        progressPercent = progress.toLong(),
                        teacherNote = note,
                        dateStr = AnsFormatters.todayDateStr()
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddDailyReportDialog(
    student: Student,
    onDismiss: () -> Unit,
    onSave: (DailyReport) -> Unit
) {
    var mealStatus by remember { mutableStateOf("habis") }
    var mealMenu by remember { mutableStateOf("Nasi ayam sayur bening & buah") }
    var napDuration by remember { mutableStateOf("1 jam 15 menit") }
    var napQuality by remember { mutableStateOf("nyenyak") }
    var toilet by remember { mutableStateOf("mandiri") }
    var mood by remember { mutableStateOf("ceria") }
    var activity by remember { mutableStateOf("Sholat Dhuha, senam pagi, dan sentra balok bersama teman.") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Report PAUD", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Makan Siang", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("habis", "setengah", "sedikit", "tidak_makan").forEach { code ->
                        FilterChip(selected = mealStatus == code, onClick = { mealStatus = code }, label = { Text(AnsFormatters.mealStatusLabel(code)) })
                    }
                }
                OutlinedTextField(value = mealMenu, onValueChange = { mealMenu = it }, label = { Text("Menu Makan") }, singleLine = true)

                Text("Tidur Siang", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("nyenyak", "cukup", "tidak_tidur").forEach { code ->
                        FilterChip(selected = napQuality == code, onClick = { napQuality = code }, label = { Text(AnsFormatters.napQualityLabel(code)) })
                    }
                }
                OutlinedTextField(value = napDuration, onValueChange = { napDuration = it }, label = { Text("Durasi Tidur") }, singleLine = true)

                Text("Toilet Training", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("mandiri", "dibantu", "belum").forEach { code ->
                        FilterChip(selected = toilet == code, onClick = { toilet = code }, label = { Text(AnsFormatters.toiletTrainingLabel(code)) })
                    }
                }

                Text("Suasana Hati / Mood", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ceria", "tenang", "rewel", "mengantuk").forEach { code ->
                        FilterChip(selected = mood == code, onClick = { mood = code }, label = { Text(AnsFormatters.moodLabel(code)) })
                    }
                }
                OutlinedTextField(value = activity, onValueChange = { activity = it }, label = { Text("Kegiatan & Perkembangan") }, maxLines = 3)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Guru") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    DailyReport(
                        userId = student.userId,
                        studentId = student.id,
                        studentName = student.fullName,
                        branchId = student.branchId,
                        dateStr = AnsFormatters.todayDateStr(),
                        mealStatus = mealStatus,
                        mealMenu = mealMenu,
                        napDuration = napDuration,
                        napQuality = napQuality,
                        toiletTraining = toilet,
                        activitySummary = activity.ifBlank { "Kegiatan sentra harian." },
                        mood = mood,
                        teacherNote = note
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
