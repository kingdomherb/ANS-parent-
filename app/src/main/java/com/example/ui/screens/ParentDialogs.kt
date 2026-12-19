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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AnsBranches
import com.example.data.SchoolNotification
import com.example.data.Student
import com.example.data.Teacher
import com.example.data.UserProfile
import com.example.ui.components.AnsCenteredLogo

@Composable
fun ParentProfileDialog(
    profile: UserProfile?,
    authEmail: String,
    authName: String,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(profile) { mutableStateOf(profile?.fullName?.ifBlank { authName } ?: authName) }
    var email by remember(profile) { mutableStateOf(profile?.email?.ifBlank { authEmail } ?: authEmail) }
    var phone by remember(profile) { mutableStateOf(profile?.phoneNumber ?: "") }
    var branchId by remember(profile) { mutableStateOf(profile?.branchId ?: AnsBranches.PANCASILA.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnsCenteredLogo(size = 38.dp, showShadow = false)
                Column {
                    Text("Profil Orang Tua", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (isAdmin) "Akun Admin Terverifikasi" else "Akun Orang Tua / Wali",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAdmin) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nama Lengkap Orang Tua") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Orang Tua") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor HP / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Cabang Sekolah Pilihan", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnsBranches.ALL.forEach { b ->
                        FilterChip(
                            selected = branchId == b.id,
                            onClick = { branchId = b.id },
                            label = { Text(b.shortName) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Keluar dari Akun")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(fullName, email, phone, branchId); onDismiss() }) {
                Text("Simpan Profil")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudentDialog(
    initial: Student?,
    defaultBranchId: String,
    defaultParentName: String,
    defaultParentEmail: String,
    defaultParentPhone: String,
    teachers: List<Teacher>,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var branchId by remember { mutableStateOf(initial?.branchId ?: defaultBranchId) }
    val branch = AnsBranches.byId(branchId)
    val branchTeachers = teachers.filter { it.branchId == branchId }

    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var nis by remember { mutableStateOf(initial?.nis ?: "") }
    var className by remember { mutableStateOf(initial?.className ?: branch.classes.first()) }
    var teacherName by remember { mutableStateOf(initial?.homeroomTeacher ?: branchTeachers.firstOrNull()?.fullName.orEmpty()) }
    var gender by remember { mutableStateOf(initial?.gender ?: "L") }
    var birthDate by remember { mutableStateOf(initial?.birthDate ?: "") }
    var parentName by remember { mutableStateOf(initial?.parentName?.ifBlank { defaultParentName } ?: defaultParentName) }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone?.ifBlank { defaultParentPhone } ?: defaultParentPhone) }
    var parentEmail by remember { mutableStateOf(initial?.parentEmail?.ifBlank { defaultParentEmail } ?: defaultParentEmail) }
    var photoUri by remember { mutableStateOf(initial?.photoUri ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }

    var classMenuExpanded by remember { mutableStateOf(false) }
    var teacherMenuExpanded by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Daftarkan Profil Anak" else "Ubah Profil Anak") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Zero-permission Photo Picker
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.clickable {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri.isNotBlank()) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Foto anak",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(58.dp).clip(CircleShape)
                            )
                        } else {
                            Icon(Icons.Filled.PhotoCamera, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column {
                        Text("Foto Profil Anak", style = MaterialTheme.typography.titleSmall)
                        Text("Ketuk untuk memilih foto dari galeri", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Text("Pilih Cabang", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnsBranches.ALL.forEach { b ->
                        FilterChip(
                            selected = branchId == b.id,
                            onClick = {
                                branchId = b.id
                                className = b.classes.first()
                                teacherName = teachers.firstOrNull { it.branchId == b.id }?.fullName.orEmpty()
                            },
                            label = { Text(b.shortName) }
                        )
                    }
                }

                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap Anak *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nis, onValueChange = { nis = it }, label = { Text("NIS / Nomor Induk") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(expanded = classMenuExpanded, onExpandedChange = { classMenuExpanded = !classMenuExpanded }) {
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Kelas") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classMenuExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = classMenuExpanded, onDismissRequest = { classMenuExpanded = false }) {
                        branch.classes.forEach { cls ->
                            DropdownMenuItem(text = { Text(cls) }, onClick = { className = cls; classMenuExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = teacherMenuExpanded, onExpandedChange = { teacherMenuExpanded = !teacherMenuExpanded }) {
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = { teacherName = it },
                        label = { Text("Wali Kelas (5 Guru ${branch.shortName})") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = teacherMenuExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = teacherMenuExpanded, onDismissRequest = { teacherMenuExpanded = false }) {
                        branchTeachers.forEach { t ->
                            DropdownMenuItem(text = { Text(t.fullName) }, onClick = { teacherName = t.fullName; teacherMenuExpanded = false })
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
                    FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
                }

                OutlinedTextField(value = birthDate, onValueChange = { birthDate = it }, label = { Text("Tanggal Lahir (mis. 2021-05-12)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Nama Orang Tua / Wali *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("No. HP / WhatsApp Orang Tua") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = parentEmail, onValueChange = { parentEmail = it }, label = { Text("Email Orang Tua") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat Rumah") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = fullName.isNotBlank() && parentName.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: Student()).copy(
                            branchId = branchId,
                            fullName = fullName,
                            nis = nis,
                            className = className,
                            homeroomTeacher = teacherName.ifBlank { branchTeachers.firstOrNull()?.fullName ?: "Wali Kelas ANS" },
                            gender = gender,
                            birthDate = birthDate,
                            parentName = parentName,
                            parentPhone = parentPhone,
                            parentEmail = parentEmail,
                            photoUri = photoUri,
                            address = address
                        )
                    )
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun NotificationsDialog(
    notifications: List<SchoolNotification>,
    onMarkRead: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notifikasi Sekolah", style = MaterialTheme.typography.titleLarge) },
        text = {
            if (notifications.isEmpty()) {
                Text("Belum ada notifikasi baru.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.id }) { n ->
                        Card(
                            onClick = { if (!n.readFlag) onMarkRead(n.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (!n.readFlag) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (!n.readFlag) FontWeight.Bold else FontWeight.Medium), modifier = Modifier.weight(1f))
                                    Text(n.dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}
