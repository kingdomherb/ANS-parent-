package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AnsBranches
import com.example.data.AnsFormatters
import com.example.data.AttendanceRecord
import com.example.data.Invoice
import com.example.data.SchoolNotification
import com.example.data.Student
import com.example.data.TahfidzRecord
import com.example.data.Teacher
import com.example.data.UserProfile
import com.example.ui.components.AnsEmptyState
import com.example.ui.components.BranchSelectorRow
import com.example.ui.components.MetricSummaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    students: List<Student>,
    selectedStudent: Student?,
    selectedBranchId: String,
    attendance: List<AttendanceRecord>,
    tahfidz: List<TahfidzRecord>,
    invoices: List<Invoice>,
    notifications: List<SchoolNotification>,
    teachers: List<Teacher>,
    onSelectBranch: (String) -> Unit,
    onSelectStudent: (String) -> Unit,
    onAddStudentClick: () -> Unit,
    onEditStudentClick: (Student) -> Unit,
    onUpdateStudentPhoto: (Student, String) -> Unit,
    onQuickNavigate: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBranch = AnsBranches.byId(selectedStudent?.branchId ?: selectedBranchId)
    val branchTeachers = teachers.filter { it.branchId == activeBranch.id }
    val monthKey = AnsFormatters.currentMonthKey()
    val childAttendance = if (selectedStudent != null) {
        attendance.filter { it.studentId == selectedStudent.id && it.monthKey == monthKey }
    } else attendance.filter { it.monthKey == monthKey }
    val hadirCount = childAttendance.count { it.status == "hadir" }
    val childTahfidzCount = if (selectedStudent != null) {
        tahfidz.count { it.studentId == selectedStudent.id }
    } else tahfidz.size
    val unpaidTotal = (if (selectedStudent != null) {
        invoices.filter { it.studentId == selectedStudent.id }
    } else invoices).filter { it.status != "lunas" }.sumOf { it.amountRupiah }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null && selectedStudent != null) {
            onUpdateStudentPhoto(selectedStudent, uri.toString())
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Greeting & Branch Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Assalamu'alaikum, ${userProfile?.fullName?.takeIf { it.isNotBlank() } ?: "Ayah & Bunda"}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Pilih cabang sekolah untuk melihat wali kelas, guru, dan informasi ananda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BranchSelectorRow(
                    selectedBranchId = selectedBranchId,
                    onSelectBranch = onSelectBranch
                )
            }
        }

        // Student Switcher Row
        if (students.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    students.forEach { stu ->
                        val isSelected = stu.id == selectedStudent?.id
                        Surface(
                            onClick = { onSelectStudent(stu.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Person, null, modifier = Modifier.size(16.dp))
                                Text(stu.fullName.substringBefore(" "), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Surface(
                        onClick = onAddStudentClick,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_student_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                            Text("Tambah Anak", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Profil Anak Hero Card
        item {
            if (selectedStudent != null) {
                ChildProfileHeroCard(
                    student = selectedStudent,
                    branchName = activeBranch.name,
                    branchAddress = activeBranch.address,
                    onEditClick = { onEditStudentClick(selectedStudent) },
                    onPickPhotoClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
            } else {
                AnsEmptyState(
                    icon = Icons.Filled.ChildCare,
                    title = "Belum Ada Profil Anak",
                    description = "Daftarkan data ananda (nama, kelas, wali kelas, cabang, dan kontak orang tua) untuk mulai memantau absensi, tahfidz, daily report PAUD, dan SPP.",
                    actionLabel = "Daftarkan Anak",
                    onAction = onAddStudentClick
                )
            }
        }

        // Ringkasan Cepat (3 Metrik)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricSummaryCard(
                    title = "Hadir Bulan Ini",
                    value = "$hadirCount",
                    icon = Icons.Filled.CheckCircle,
                    tint = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryCard(
                    title = "Setoran Tahfidz",
                    value = "$childTahfidzCount",
                    icon = Icons.Filled.AutoStories,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryCard(
                    title = "Tagihan Aktif",
                    value = if (unpaidTotal == 0L) "Lunas" else "${unpaidTotal / 1000}rb",
                    icon = Icons.Filled.Payments,
                    tint = if (unpaidTotal == 0L) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                    containerColor = if (unpaidTotal == 0L) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Menu Cepat Fitur Utama
        item {
            SectionHeader(title = "Menu Cepat")
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Absensi", Icons.Filled.CheckCircle, MaterialTheme.colorScheme.primary, Modifier.weight(1f)) {
                    onQuickNavigate("academic_attendance")
                }
                QuickActionTile("Tahfidz", Icons.Filled.AutoStories, MaterialTheme.colorScheme.secondary, Modifier.weight(1f)) {
                    onQuickNavigate("academic_tahfidz")
                }
                QuickActionTile("Daily PAUD", Icons.Filled.ChildCare, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f)) {
                    onQuickNavigate("academic_daily")
                }
                QuickActionTile("Kalender", Icons.Filled.CalendarMonth, MaterialTheme.colorScheme.error, Modifier.weight(1f)) {
                    onQuickNavigate("info_calendar")
                }
            }
        }

        // Notifikasi Sekolah Terbaru
        item {
            SectionHeader(
                title = "Notifikasi Sekolah",
                actionText = if (notifications.isNotEmpty()) "Lihat Semua" else null,
                onAction = onOpenNotifications
            )
        }
        if (notifications.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Notifikasi absensi, tahfidz, daily report, dan tagihan akan muncul otomatis di sini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(notifications.take(2), key = { it.id }) { notif ->
                Card(
                    onClick = onOpenNotifications,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!notif.readFlag) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Notifications, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(notif.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Text(notif.dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Informasi Cabang & 5 Guru
        item {
            SectionHeader(title = "5 Guru ${activeBranch.name}")
        }
        items(branchTeachers, key = { it.id.ifBlank { it.fullName } }) { teacher ->
            TeacherInfoCard(teacher = teacher)
        }
    }
}

@Composable
private fun ChildProfileHeroCard(
    student: Student,
    branchName: String,
    branchAddress: String,
    onEditClick: () -> Unit,
    onPickPhotoClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Top Gradient Header with Photo & Identity
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0B7DC2), Color(0xFF0D9488), Color(0xFF4E9A3E))
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Photo Picker Avatar
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clickable(onClick = onPickPhotoClick)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                                .border(2.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (student.photoUri.isNotBlank()) {
                                AsyncImage(
                                    model = student.photoUri,
                                    contentDescription = "Foto profil ${student.fullName}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Text(
                                    text = student.fullName.take(1).uppercase(),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = "Ubah foto anak",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusBadge(
                            text = branchName,
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White
                        )
                        Text(
                            text = student.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${student.className}${if (student.nis.isNotBlank()) " • NIS ${student.nis}" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }

                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.testTag("edit_student_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Ubah profil anak",
                            tint = Color.White
                        )
                    }
                }
            }

            // Bottom Detail Section (Wali Kelas, Cabang, Data Orang Tua)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoDetailRow(Icons.Filled.School, "Wali Kelas", student.homeroomTeacher)
                InfoDetailRow(Icons.Outlined.LocationOn, "Alamat Cabang", branchAddress)
                InfoDetailRow(Icons.Outlined.Badge, "Identitas", "${if (student.gender == "P") "Perempuan" else "Laki-laki"}${if (student.birthDate.isNotBlank()) " • Lahir ${student.birthDate}" else ""}")
                InfoDetailRow(Icons.Filled.Person, "Orang Tua / Wali", student.parentName)
                if (student.parentPhone.isNotBlank()) {
                    InfoDetailRow(Icons.Outlined.Phone, "No. HP / WhatsApp", student.parentPhone)
                }
                if (student.parentEmail.isNotBlank()) {
                    InfoDetailRow(Icons.Outlined.Email, "Email Orang Tua", student.parentEmail)
                }
            }
        }
    }
}

@Composable
private fun InfoDetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TeacherInfoCard(
    teacher: Teacher,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = teacher.fullName
                        .replace("Ustadzah ", "")
                        .replace("Ustadz ", "")
                        .take(1)
                        .uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = teacher.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${teacher.roleTitle} • ${teacher.assignedClass}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (teacher.specialty.isNotBlank()) {
                    Text(
                        text = "${teacher.specialty} • ${teacher.experienceYears} thn",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else {
                StatusBadge(
                    text = if (teacher.status == "cuti") "Cuti" else "Aktif",
                    containerColor = if (teacher.status == "cuti") MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (teacher.status == "cuti") MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}
