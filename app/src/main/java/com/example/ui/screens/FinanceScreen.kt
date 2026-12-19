package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AnsFormatters
import com.example.data.Invoice
import com.example.data.Student
import com.example.ui.components.AnsEmptyState
import com.example.ui.components.GradientBanner
import com.example.ui.components.StatusBadge

@Composable
fun FinanceScreen(
    isAdmin: Boolean,
    students: List<Student>,
    selectedStudent: Student?,
    invoices: List<Invoice>,
    onAddInvoice: (Invoice) -> Unit,
    onSubmitPaymentProof: (String, String, String, String) -> Unit,
    onMarkPaid: (String) -> Unit,
    onDeleteInvoice: (String) -> Unit,
    onNeedStudentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("all") }
    var showAddDialog by remember { mutableStateOf(false) }
    var proofInvoice by remember { mutableStateOf<Invoice?>(null) }

    val visibleInvoices = invoices.filter { inv ->
        val matchesStudent = selectedStudent == null || inv.studentId == selectedStudent.id || isAdmin
        val matchesStatus = statusFilter == "all" || inv.status == statusFilter
        matchesStudent && matchesStatus
    }

    val totalUnpaid = invoices.filter { it.status == "belum_lunas" }.sumOf { it.amountRupiah }
    val totalPending = invoices.filter { it.status == "menunggu_verifikasi" }.sumOf { it.amountRupiah }
    val totalPaid = invoices.filter { it.status == "lunas" }.sumOf { it.amountRupiah }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GradientBanner(
                    title = AnsFormatters.formatRupiah(totalUnpaid),
                    subtitle = "Pending verifikasi: ${AnsFormatters.formatRupiah(totalPending)} • Lunas: ${AnsFormatters.formatRupiah(totalPaid)}",
                    badgeText = "TAGIHAN BELUM LUNAS",
                    colors = listOf(Color(0xFF07598A), Color(0xFF0B7DC2))
                )
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "all" to "Semua",
                        "belum_lunas" to "Belum Lunas",
                        "menunggu_verifikasi" to "Verifikasi",
                        "lunas" to "Lunas"
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = statusFilter == code,
                            onClick = { statusFilter = code },
                            label = { Text(label) }
                        )
                    }
                }
            }
            if (visibleInvoices.isEmpty()) {
                item {
                    AnsEmptyState(
                        icon = Icons.Filled.Payments,
                        title = "Belum Ada Tagihan Sekolah",
                        description = "Catat tagihan SPP bulanan, uang kegiatan, seragam, atau buku beserta riwayat & bukti transaksi.",
                        actionLabel = "Buat Tagihan",
                        onAction = { if (students.isEmpty()) onNeedStudentClick() else showAddDialog = true }
                    )
                }
            } else {
                items(visibleInvoices, key = { it.id }) { inv ->
                    InvoiceCard(
                        invoice = inv,
                        isAdmin = isAdmin,
                        onUploadProof = { proofInvoice = inv },
                        onMarkPaid = { onMarkPaid(inv.id) },
                        onDelete = { onDeleteInvoice(inv.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { if (students.isEmpty()) onNeedStudentClick() else showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 92.dp)
                .testTag("add_invoice_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Buat tagihan baru")
        }
    }

    if (showAddDialog && students.isNotEmpty()) {
        AddInvoiceDialog(
            student = selectedStudent ?: students.first(),
            onDismiss = { showAddDialog = false },
            onSave = { inv -> onAddInvoice(inv); showAddDialog = false }
        )
    }

    proofInvoice?.let { inv ->
        SubmitProofDialog(
            invoice = inv,
            onDismiss = { proofInvoice = null },
            onSubmit = { method, ref, note ->
                onSubmitPaymentProof(inv.id, method, ref, note)
                proofInvoice = null
            }
        )
    }
}

@Composable
private fun InvoiceCard(
    invoice: Invoice,
    isAdmin: Boolean,
    onUploadProof: () -> Unit,
    onMarkPaid: () -> Unit,
    onDelete: () -> Unit
) {
    val (bg, fg) = when (invoice.status) {
        "lunas" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "menunggu_verifikasi" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(invoice.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${invoice.studentName} • ${AnsFormatters.invoiceCategoryLabel(invoice.category)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(AnsFormatters.invoiceStatusLabel(invoice.status), bg, fg)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    AnsFormatters.formatRupiah(invoice.amountRupiah),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Jatuh tempo: ${invoice.dueDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (invoice.paymentRef.isNotBlank() || invoice.proofNote.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ReceiptLong, null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(
                                "${invoice.paymentMethod.ifBlank { "Transfer" }} • Ref: ${invoice.paymentRef.ifBlank { "-" }}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            if (invoice.proofNote.isNotBlank()) {
                                Text(invoice.proofNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (invoice.status != "lunas") {
                    OutlinedButton(
                        onClick = onUploadProof,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.UploadFile, null, modifier = Modifier.padding(end = 6.dp))
                        Text(if (invoice.status == "menunggu_verifikasi") "Ubah Bukti" else "Kirim Bukti")
                    }
                }
                if (isAdmin && invoice.status != "lunas") {
                    Button(
                        onClick = onMarkPaid,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.padding(end = 6.dp))
                        Text("Verifikasi Lunas")
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus tagihan", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AddInvoiceDialog(
    student: Student,
    onDismiss: () -> Unit,
    onSave: (Invoice) -> Unit
) {
    var title by remember { mutableStateOf("SPP ${AnsFormatters.currentMonthLabel()}") }
    var category by remember { mutableStateOf("spp") }
    var amount by remember { mutableStateOf("450000") }
    var dueDate by remember { mutableStateOf("2026-12-25") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Tagihan Sekolah", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Siswa: ${student.fullName}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("spp", "kegiatan", "seragam", "buku").forEach { code ->
                        FilterChip(selected = category == code, onClick = { category = code }, label = { Text(AnsFormatters.invoiceCategoryLabel(code)) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Tagihan") }, singleLine = true)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter(Char::isDigit) },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Jatuh Tempo (YYYY-MM-DD)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    Invoice(
                        userId = student.userId,
                        studentId = student.id,
                        studentName = student.fullName,
                        branchId = student.branchId,
                        title = title.ifBlank { "SPP Bulanan" },
                        category = category,
                        monthLabel = AnsFormatters.currentMonthLabel(),
                        amountRupiah = amount.toLongOrNull() ?: 0L,
                        dueDate = dueDate.ifBlank { AnsFormatters.todayDateStr() },
                        status = "belum_lunas"
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun SubmitProofDialog(
    invoice: Invoice,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var method by remember { mutableStateOf("Transfer BSI") }
    var ref by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kirim Bukti Pembayaran", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${invoice.title} • ${AnsFormatters.formatRupiah(invoice.amountRupiah)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Transfer BSI", "QRIS ANS", "Transfer BRI", "Tunai").forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                    }
                }
                OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("No. Referensi / Struk") }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan / Nama Pengirim") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(method, ref, note) }) { Text("Kirim") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
