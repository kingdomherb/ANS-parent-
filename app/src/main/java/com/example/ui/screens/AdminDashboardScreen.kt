package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.AnsBranches
import com.example.data.AnsFormatters
import com.example.data.AnsSchoolCatalog
import com.example.data.AttendanceRecord
import com.example.data.CalendarEvent
import com.example.data.Invoice
import com.example.data.Student
import com.example.data.Teacher
import com.example.ui.components.AnsEmptyState
import com.example.ui.components.BranchSelectorRow
import com.example.ui.components.GradientBanner
import com.example.ui.components.MetricSummaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    selectedBranchId: String,
    students: List<Student>,
    teachers: List<Teacher>,
    attendance: List<AttendanceRecord>,
    invoices: List<Invoice>,
    onSelectBranch: (String) -> Unit,
    onAddStudent: () -> Unit,
    onEditStudent: (Student) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onSaveTeacher: (Teacher) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onSyncBranchTeachers: (String) -> Unit,
    onAddAnnouncement: (Announcement) -> Unit,
    onAddCalendarEvent: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var editingTeacher by remember { mutableStateOf<Teacher?>(null) }
    var showAddTeacherDialog by remember { mutableStateOf(false) }
    var showAddAnnouncementDialog by remember { mutableStateOf(false) }
    var showAddEventDialog by remember { mutableStateOf(false) }

    val activeBranch = AnsBranches.byId(selectedBranchId)
    val branchStudents = students.filter { it.branchId == activeBranch.id }
    val filteredStudents = branchStudents.filter {
        searchQuery.isBlank() ||
            it.fullName.contains(searchQuery, ignoreCase = true) ||
            it.nis.contains(searchQuery, ignoreCase = true) ||
            it.className.contains(searchQuery, ignoreCase = true) ||
            it.parentName.contains(searchQuery, ignoreCase = true)
    }
    val branchTeachers = teachers.filter { it.branchId == activeBranch.id }
    val branchAttendance = attendance.filter { it.branchId == activeBranch.id && it.status == "hadir" }
    val branchPaid = invoices.filter { it.branchId == activeBranch.id && it.status == "lunas" }.sumOf { it.amountRupiah }
    val branchPending = invoices.filter { it.branchId == activeBranch.id && it.status == "menunggu_verifikasi" }.size

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            listOf("Ringkasan", "Database Siswa", "5 Guru & Info").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            BranchSelectorRow(selectedBranchId = selectedBranchId, onSelectBranch = onSelectBranch)
        }

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientBanner(
                        title = "Admin ${activeBranch.name}",
                        subtitle = if (isAdmin) "Akses Admin Pusat/Cabang terverifikasi (${AnsSchoolCatalog.ADMIN_EMAIL})."
                        else "Mode tampilan cabang untuk orang tua. Login sebagai admin (${AnsSchoolCatalog.ADMIN_EMAIL}) untuk mengelola data lintas akun.",
                        badgeText = if (isAdmin) "ADMIN VERIFIED" else "DASHBOARD CABANG",
                        colors = listOf(Color(0xFF12263A), Color(0xFF0B7DC2)),
                        trailing = {
                            Icon(
                                imageVector = if (isAdmin) Icons.Filled.VerifiedUser else Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricSummaryCard(
                            "Siswa Cabang",
                            "${branchStudents.size}",
                            Icons.Filled.Groups,
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer,
                            Modifier.weight(1f)
                        )
                        MetricSummaryCard(
                            "Guru Cabang",
                            "${branchTeachers.size}",
                            Icons.Filled.School,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.secondaryContainer,
                            Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricSummaryCard(
                            "Total Hadir",
                            "${branchAttendance.size}",
                            Icons.Filled.VerifiedUser,
                            Color(0xFF2E7D32),
                            Color(0xFFE2F3DC),
                            Modifier.weight(1f)
                        )
                        MetricSummaryCard(
                            "Menunggu Verif.",
                            "$branchPending",
                            Icons.Filled.Payments,
                            MaterialTheme.colorScheme.tertiary,
                            MaterialTheme.colorScheme.tertiaryContainer,
                            Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Perbandingan Siswa 4 Cabang", style = MaterialTheme.typography.titleMedium)
                            val counts = AnsBranches.ALL.map { b ->
                                b.shortName to students.count { it.branchId == b.id }
                            }
                            BranchBarChart(counts = counts)
                            Text(
                                "Pemasukan SPP Lunas (${activeBranch.shortName}): ${AnsFormatters.formatRupiah(branchPaid)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                item {
                    SectionHeader(title = "Aksi Cepat Admin Cabang")
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onAddStudent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.PersonAdd, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Siswa", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAddAnnouncementDialog = true },
                            enabled = isAdmin,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.Campaign, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Info", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAddEventDialog = true },
                            enabled = isAdmin,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Agenda", maxLines = 1)
                        }
                    }
                }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari nama siswa, NIS, kelas, orang tua…") },
                        leadingIcon = { Icon(Icons.Filled.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${filteredStudents.size} Siswa • ${activeBranch.name}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Button(onClick = onAddStudent, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Tambah Siswa")
                        }
                    }
                }
                if (filteredStudents.isEmpty()) {
                    item {
                        AnsEmptyState(
                            icon = Icons.Filled.Groups,
                            title = "Database Siswa Kosong di Cabang Ini",
                            description = "Tambahkan data siswa baru untuk cabang ${activeBranch.name}.",
                            actionLabel = "Tambah Siswa",
                            onAction = onAddStudent
                        )
                    }
                } else {
                    items(filteredStudents, key = { it.id }) { stu ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(stu.fullName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${stu.className}${if (stu.nis.isNotBlank()) " • NIS ${stu.nis}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text("Wali Kelas: ${stu.homeroomTeacher}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        "Ortu: ${stu.parentName} ${if (stu.parentPhone.isNotBlank()) "• ${stu.parentPhone}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onEditStudent(stu) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Ubah siswa", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteStudent(stu.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus siswa", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Manajemen 5 Guru ${activeBranch.name}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Setiap cabang ANS Islamic School memiliki 5 guru resmi. Admin dapat menyinkronkan, menambah, atau mengubah data guru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isAdmin) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { showAddTeacherDialog = true }, shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text("Tambah Guru")
                                    }
                                    OutlinedButton(onClick = { onSyncBranchTeachers(activeBranch.id) }, shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Filled.Sync, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text("Sinkron 5 Guru")
                                    }
                                }
                            }
                        }
                    }
                }
                items(branchTeachers, key = { it.id.ifBlank { it.fullName } }) { teacher ->
                    TeacherInfoCard(
                        teacher = teacher,
                        trailing = if (isAdmin) {
                            {
                                Row {
                                    IconButton(onClick = { editingTeacher = teacher }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Ubah guru", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    if (!teacher.id.startsWith("t_")) {
                                        IconButton(onClick = { onDeleteTeacher(teacher.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus guru", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        } else null
                    )
                }
            }
        }
    }

    if (showAddTeacherDialog || editingTeacher != null) {
        val base = editingTeacher ?: Teacher(branchId = activeBranch.id)
        TeacherFormDialog(
            initial = base,
            onDismiss = { showAddTeacherDialog = false; editingTeacher = null },
            onSave = { updated ->
                val clean = if (updated.id.startsWith("t_")) updated.copy(id = "") else updated
                onSaveTeacher(clean)
                showAddTeacherDialog = false
                editingTeacher = null
            }
        )
    }

    if (showAddAnnouncementDialog) {
        AddAnnouncementDialog(
            defaultBranchId = activeBranch.id,
            onDismiss = { showAddAnnouncementDialog = false },
            onSave = { onAddAnnouncement(it); showAddAnnouncementDialog = false }
        )
    }

    if (showAddEventDialog) {
        AddCalendarEventDialog(
            defaultBranchId = activeBranch.id,
            onDismiss = { showAddEventDialog = false },
            onSave = { onAddCalendarEvent(it); showAddEventDialog = false }
        )
    }
}

@Composable
private fun BranchBarChart(counts: List<Pair<String, Int>>) {
    val maxVal = (counts.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val colors = listOf(Color(0xFF0B7DC2), Color(0xFF4E9A3E), Color(0xFFD99A00), Color(0xFFD9382E))

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val barCount = counts.size.coerceAtLeast(1)
            val gap = 24f
            val totalGap = gap * (barCount + 1)
            val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(24f)
            counts.forEachIndexed { index, pair ->
                val ratio = (pair.second.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                val barHeight = if (pair.second == 0) 12f else size.height * ratio
                val x = gap + index * (barWidth + gap)
                val y = size.height - barHeight
                drawRoundRect(
                    color = colors[index % colors.size].copy(alpha = 0.14f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = colors[index % colors.size],
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            counts.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$value", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun TeacherFormDialog(
    initial: Teacher,
    onDismiss: () -> Unit,
    onSave: (Teacher) -> Unit
) {
    var name by remember { mutableStateOf(initial.fullName) }
    var role by remember { mutableStateOf(initial.roleTitle) }
    var className by remember { mutableStateOf(initial.assignedClass) }
    var specialty by remember { mutableStateOf(initial.specialty) }
    var exp by remember { mutableStateOf(initial.experienceYears.toString()) }
    var status by remember { mutableStateOf(initial.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.fullName.isBlank()) "Tambah Guru Cabang" else "Ubah Data Guru") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap & Gelar") }, singleLine = true)
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Jabatan (mis. Wali Kelas)") }, singleLine = true)
                OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Kelas Ampuan") }, singleLine = true)
                OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Bidang / Keahlian") }, singleLine = true)
                OutlinedTextField(
                    value = exp,
                    onValueChange = { exp = it.filter(Char::isDigit) },
                    label = { Text("Pengalaman (tahun)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = status == "aktif", onClick = { status = "aktif" }, label = { Text("Aktif") })
                    FilterChip(selected = status == "cuti", onClick = { status = "cuti" }, label = { Text("Cuti") })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        fullName = name.ifBlank { "Ustadzah Baru" },
                        roleTitle = role.ifBlank { "Wali Kelas" },
                        assignedClass = className.ifBlank { "TK A" },
                        specialty = specialty,
                        experienceYears = exp.toLongOrNull() ?: 1L,
                        status = status
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddAnnouncementDialog(
    defaultBranchId: String,
    onDismiss: () -> Unit,
    onSave: (Announcement) -> Unit
) {
    var branchId by remember { mutableStateOf("all") }
    var category by remember { mutableStateOf("pengumuman") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Terbitkan Pengumuman") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = branchId == "all", onClick = { branchId = "all" }, label = { Text("Semua Cabang") })
                    FilterChip(selected = branchId == defaultBranchId, onClick = { branchId = defaultBranchId }, label = { Text(AnsBranches.byId(defaultBranchId).shortName) })
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("pengumuman", "lomba", "agenda", "libur").forEach { code ->
                        FilterChip(selected = category == code, onClick = { category = code }, label = { Text(AnsFormatters.announcementCategoryLabel(code)) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Pengumuman") }, singleLine = true)
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Isi Pengumuman") }, maxLines = 4)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Sematkan di atas", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && body.isNotBlank(),
                onClick = {
                    onSave(
                        Announcement(
                            branchId = branchId,
                            title = title,
                            body = body,
                            category = category,
                            dateStr = AnsFormatters.todayDateStr(),
                            authorName = "Admin ${AnsBranches.displayName(branchId)}",
                            pinned = pinned
                        )
                    )
                }
            ) { Text("Terbitkan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddCalendarEventDialog(
    defaultBranchId: String,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit
) {
    var branchId by remember { mutableStateOf("all") }
    var eventType by remember { mutableStateOf("kegiatan") }
    var title by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf(AnsFormatters.todayDateStr()) }
    var timeLabel by remember { mutableStateOf("08.00 - 11.00") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Agenda Kalender") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = branchId == "all", onClick = { branchId = "all" }, label = { Text("Semua") })
                    FilterChip(selected = branchId == defaultBranchId, onClick = { branchId = defaultBranchId }, label = { Text(AnsBranches.byId(defaultBranchId).shortName) })
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("kegiatan", "lomba", "agenda", "libur").forEach { code ->
                        FilterChip(selected = eventType == code, onClick = { eventType = code }, label = { Text(AnsFormatters.eventTypeLabel(code)) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Kegiatan") }, singleLine = true)
                OutlinedTextField(value = eventDate, onValueChange = { eventDate = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Waktu") }, singleLine = true)
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Lokasi") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Keterangan") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        CalendarEvent(
                            branchId = branchId,
                            title = title,
                            eventDate = eventDate,
                            eventType = eventType,
                            timeLabel = timeLabel,
                            location = location,
                            description = description
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
