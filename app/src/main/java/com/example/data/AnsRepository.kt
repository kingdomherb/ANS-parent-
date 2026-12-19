package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AnsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "Pengguna harus masuk dengan Google terlebih dahulu." }
        return uid
    }

    fun isCurrentUserBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(AnsSchoolCatalog.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- USER PROFILE ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(userId, OperationType.GET, path)
    }

    suspend fun checkAdminMarker(userId: String): Boolean {
        if (isCurrentUserBootstrappedAdmin()) return true
        return try {
            val snap = db.collection("admins").document(userId).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveUserProfile(
        fullName: String,
        email: String,
        phoneNumber: String,
        branchId: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        val path = "users/$uid"
        return try {
            val validName = fullName.trim().ifBlank { "Orang Tua ANS" }.take(80)
            val validEmail = email.trim().take(120)
            val validPhone = phoneNumber.trim().take(30)
            val validBranch = AnsBranches.byId(branchId).id
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to validName,
                    "email" to validEmail,
                    "phoneNumber" to validPhone,
                    "branchId" to validBranch,
                    "role" to "parent",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "fullName" to validName,
                    "email" to validEmail,
                    "phoneNumber" to validPhone,
                    "branchId" to validBranch,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- STUDENTS ---
    fun observeStudents(userId: String, isAdminView: Boolean): Flow<List<Student>> {
        val query: Query = if (isAdminView) {
            db.collection("students")
        } else {
            db.collection("students").whereEqualTo("userId", userId)
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(Student::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.fullName.lowercase() }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "students")
    }

    suspend fun saveStudent(student: Student): Result<String> {
        var path = "students"
        return try {
            val uid = requireUserId()
            val ownerUid = student.userId.ifBlank { uid }
            val cleanName = student.fullName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Nama lengkap anak wajib diisi." }
            val cleanClass = student.className.trim().ifBlank { "TK A - Al-Fatih" }.take(50)
            val cleanTeacher = student.homeroomTeacher.trim().ifBlank { "Ustadzah Siti Aminah, S.Pd." }.take(80)
            val cleanParent = student.parentName.trim().ifBlank { "Orang Tua" }.take(80)
            val cleanBranch = AnsBranches.byId(student.branchId).id
            val cleanGender = if (student.gender == "P") "P" else "L"

            if (student.id.isBlank()) {
                val docRef = db.collection("students").document()
                path = docRef.path
                val payload = mapOf(
                    "userId" to ownerUid,
                    "branchId" to cleanBranch,
                    "fullName" to cleanName,
                    "nis" to student.nis.trim().take(32),
                    "className" to cleanClass,
                    "homeroomTeacher" to cleanTeacher,
                    "gender" to cleanGender,
                    "birthDate" to student.birthDate.trim().take(30),
                    "parentName" to cleanParent,
                    "parentPhone" to student.parentPhone.trim().take(30),
                    "parentEmail" to student.parentEmail.trim().take(120),
                    "photoUri" to student.photoUri.trim().take(500),
                    "address" to student.address.trim().take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = db.collection("students").document(student.id)
                path = docRef.path
                val updates = mapOf(
                    "branchId" to cleanBranch,
                    "fullName" to cleanName,
                    "nis" to student.nis.trim().take(32),
                    "className" to cleanClass,
                    "homeroomTeacher" to cleanTeacher,
                    "gender" to cleanGender,
                    "birthDate" to student.birthDate.trim().take(30),
                    "parentName" to cleanParent,
                    "parentPhone" to student.parentPhone.trim().take(30),
                    "parentEmail" to student.parentEmail.trim().take(120),
                    "photoUri" to student.photoUri.trim().take(500),
                    "address" to student.address.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                Result.success(student.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(studentId: String): Result<Unit> {
        val path = "students/$studentId"
        return try {
            requireUserId()
            require(studentId.isNotBlank())
            db.collection("students").document(studentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ATTENDANCE ---
    fun observeAttendance(userId: String, isAdminView: Boolean): Flow<List<AttendanceRecord>> {
        val query = if (isAdminView) db.collection("attendance") else db.collection("attendance").whereEqualTo("userId", userId)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateStr }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "attendance")
    }

    suspend fun addAttendance(record: AttendanceRecord): Result<Unit> {
        var path = "attendance"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("attendance").document()
            path = docRef.path
            val dateStr = record.dateStr.trim().ifBlank { AnsFormatters.todayDateStr() }.take(20)
            val monthKey = if (dateStr.length >= 7) dateStr.substring(0, 7) else AnsFormatters.currentMonthKey()
            val status = if (record.status in listOf("hadir", "izin", "sakit", "alfa")) record.status else "hadir"
            val payload = mapOf(
                "userId" to record.userId.ifBlank { uid },
                "studentId" to record.studentId,
                "studentName" to record.studentName.trim().take(80),
                "branchId" to AnsBranches.byId(record.branchId).id,
                "className" to record.className.trim().take(50),
                "dateStr" to dateStr,
                "monthKey" to monthKey,
                "status" to status,
                "checkInTime" to record.checkInTime.trim().take(16),
                "checkOutTime" to record.checkOutTime.trim().take(16),
                "lateMinutes" to record.lateMinutes.coerceIn(0L, 480L),
                "note" to record.note.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            addNotificationInternal(
                targetUserId = record.userId.ifBlank { uid },
                branchId = AnsBranches.byId(record.branchId).id,
                title = "Absensi ${record.studentName}: ${AnsFormatters.statusAttendanceLabel(status)}",
                message = "Tanggal $dateStr${if (record.checkInTime.isNotBlank()) " • Datang ${record.checkInTime}" else ""}${if (record.lateMinutes > 0) " (Terlambat ${record.lateMinutes} mnt)" else ""}",
                category = "absensi",
                dateStr = dateStr
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAttendance(recordId: String): Result<Unit> {
        val path = "attendance/$recordId"
        return try {
            requireUserId()
            db.collection("attendance").document(recordId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- TAHFIDZ ---
    fun observeTahfidz(userId: String, isAdminView: Boolean): Flow<List<TahfidzRecord>> {
        val query = if (isAdminView) db.collection("tahfidz") else db.collection("tahfidz").whereEqualTo("userId", userId)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(TahfidzRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateStr }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "tahfidz")
    }

    suspend fun addTahfidz(record: TahfidzRecord): Result<Unit> {
        var path = "tahfidz"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("tahfidz").document()
            path = docRef.path
            val dateStr = record.dateStr.trim().ifBlank { AnsFormatters.todayDateStr() }.take(20)
            val recType = if (record.recordType == "murojaah") "murojaah" else "hafalan"
            val quality = if (record.quality in listOf("mumtaz", "jayyid_jiddan", "jayyid", "perlu_bimbingan")) record.quality else "jayyid"
            val payload = mapOf(
                "userId" to record.userId.ifBlank { uid },
                "studentId" to record.studentId,
                "studentName" to record.studentName.trim().take(80),
                "branchId" to AnsBranches.byId(record.branchId).id,
                "surahName" to record.surahName.trim().take(60),
                "ayatRange" to record.ayatRange.trim().take(40),
                "recordType" to recType,
                "quality" to quality,
                "progressPercent" to record.progressPercent.coerceIn(0L, 100L),
                "teacherNote" to record.teacherNote.trim().take(300),
                "dateStr" to dateStr,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            addNotificationInternal(
                targetUserId = record.userId.ifBlank { uid },
                branchId = AnsBranches.byId(record.branchId).id,
                title = "Update Tahfidz ${record.studentName}",
                message = "${if (recType == "murojaah") "Murojaah" else "Hafalan"} QS. ${record.surahName} ayat ${record.ayatRange} (${AnsFormatters.tahfidzQualityLabel(quality)})",
                category = "tahfidz",
                dateStr = dateStr
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTahfidz(recordId: String): Result<Unit> {
        val path = "tahfidz/$recordId"
        return try {
            requireUserId()
            db.collection("tahfidz").document(recordId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- DAILY REPORT PAUD ---
    fun observeDailyReports(userId: String, isAdminView: Boolean): Flow<List<DailyReport>> {
        val query = if (isAdminView) db.collection("daily_reports") else db.collection("daily_reports").whereEqualTo("userId", userId)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(DailyReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateStr }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "daily_reports")
    }

    suspend fun addDailyReport(report: DailyReport): Result<Unit> {
        var path = "daily_reports"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("daily_reports").document()
            path = docRef.path
            val dateStr = report.dateStr.trim().ifBlank { AnsFormatters.todayDateStr() }.take(20)
            val payload = mapOf(
                "userId" to report.userId.ifBlank { uid },
                "studentId" to report.studentId,
                "studentName" to report.studentName.trim().take(80),
                "branchId" to AnsBranches.byId(report.branchId).id,
                "dateStr" to dateStr,
                "mealStatus" to report.mealStatus.takeIf { it in listOf("habis", "setengah", "sedikit", "tidak_makan") }.orEmpty().ifBlank { "habis" },
                "mealMenu" to report.mealMenu.trim().take(120),
                "napDuration" to report.napDuration.trim().take(40),
                "napQuality" to report.napQuality.takeIf { it in listOf("nyenyak", "cukup", "tidak_tidur") }.orEmpty().ifBlank { "nyenyak" },
                "toiletTraining" to report.toiletTraining.takeIf { it in listOf("mandiri", "dibantu", "belum") }.orEmpty().ifBlank { "mandiri" },
                "activitySummary" to report.activitySummary.trim().ifBlank { "Kegiatan sentra dan bermain bersama teman." }.take(300),
                "mood" to report.mood.takeIf { it in listOf("ceria", "tenang", "rewel", "mengantuk") }.orEmpty().ifBlank { "ceria" },
                "teacherNote" to report.teacherNote.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            addNotificationInternal(
                targetUserId = report.userId.ifBlank { uid },
                branchId = AnsBranches.byId(report.branchId).id,
                title = "Daily Report PAUD ${report.studentName}",
                message = "Makan: ${AnsFormatters.mealStatusLabel(report.mealStatus)} • Mood: ${AnsFormatters.moodLabel(report.mood)} • Toilet: ${AnsFormatters.toiletTrainingLabel(report.toiletTraining)}",
                category = "daily",
                dateStr = dateStr
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyReport(reportId: String): Result<Unit> {
        val path = "daily_reports/$reportId"
        return try {
            requireUserId()
            db.collection("daily_reports").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- INVOICES (KEUANGAN SEKOLAH) ---
    fun observeInvoices(userId: String, isAdminView: Boolean): Flow<List<Invoice>> {
        val query = if (isAdminView) db.collection("invoices") else db.collection("invoices").whereEqualTo("userId", userId)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(Invoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dueDate }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "invoices")
    }

    suspend fun addInvoice(invoice: Invoice): Result<Unit> {
        var path = "invoices"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("invoices").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to invoice.userId.ifBlank { uid },
                "studentId" to invoice.studentId,
                "studentName" to invoice.studentName.trim().take(80),
                "branchId" to AnsBranches.byId(invoice.branchId).id,
                "title" to invoice.title.trim().take(100),
                "category" to invoice.category.takeIf { it in listOf("spp", "kegiatan", "seragam", "buku") }.orEmpty().ifBlank { "spp" },
                "monthLabel" to invoice.monthLabel.trim().take(40),
                "amountRupiah" to invoice.amountRupiah.coerceIn(0L, 100_000_000L),
                "dueDate" to invoice.dueDate.trim().ifBlank { AnsFormatters.todayDateStr() }.take(30),
                "status" to invoice.status.takeIf { it in listOf("belum_lunas", "menunggu_verifikasi", "lunas") }.orEmpty().ifBlank { "belum_lunas" },
                "paymentMethod" to invoice.paymentMethod.trim().take(40),
                "paymentRef" to invoice.paymentRef.trim().take(80),
                "paidAtStr" to invoice.paidAtStr.trim().take(30),
                "proofNote" to invoice.proofNote.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            addNotificationInternal(
                targetUserId = invoice.userId.ifBlank { uid },
                branchId = AnsBranches.byId(invoice.branchId).id,
                title = "Tagihan Baru: ${invoice.title}",
                message = "${AnsFormatters.formatRupiah(invoice.amountRupiah)} • Jatuh tempo ${invoice.dueDate}",
                category = "keuangan",
                dateStr = AnsFormatters.todayDateStr()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitPaymentProof(
        invoiceId: String,
        paymentMethod: String,
        paymentRef: String,
        proofNote: String
    ): Result<Unit> {
        val path = "invoices/$invoiceId"
        return try {
            requireUserId()
            val docRef = db.collection("invoices").document(invoiceId)
            val updates = mapOf(
                "status" to "menunggu_verifikasi",
                "paymentMethod" to paymentMethod.trim().take(40),
                "paymentRef" to paymentRef.trim().take(80),
                "paidAtStr" to AnsFormatters.todayDateStr(),
                "proofNote" to proofNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markInvoiceVerifiedPaid(invoiceId: String): Result<Unit> {
        val path = "invoices/$invoiceId"
        return try {
            requireUserId()
            db.collection("invoices").document(invoiceId).update(
                mapOf(
                    "status" to "lunas",
                    "paidAtStr" to AnsFormatters.todayDateStr(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteInvoice(invoiceId: String): Result<Unit> {
        val path = "invoices/$invoiceId"
        return try {
            requireUserId()
            db.collection("invoices").document(invoiceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---
    fun observeNotifications(userId: String): Flow<List<SchoolNotification>> =
        db.collection("notifications").whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(SchoolNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "notifications")

    private suspend fun addNotificationInternal(
        targetUserId: String,
        branchId: String,
        title: String,
        message: String,
        category: String,
        dateStr: String
    ) {
        try {
            val docRef = db.collection("notifications").document()
            val payload = mapOf(
                "userId" to targetUserId,
                "branchId" to branchId,
                "title" to title.take(100),
                "message" to message.take(400),
                "category" to category,
                "readFlag" to false,
                "dateStr" to dateStr.take(30),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val path = "notifications/$notifId"
        return try {
            requireUserId()
            db.collection("notifications").document(notifId).update(
                mapOf(
                    "readFlag" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- TEACHERS (Admin-managed Firestore catalog overlaid with official 20 defaults) ---
    fun observeTeachers(userId: String): Flow<List<Teacher>> =
        db.collection("teachers")
            .snapshots()
            .map { snap ->
                snap.toObjects(Teacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(userId, OperationType.LIST, "teachers")

    suspend fun saveTeacher(teacher: Teacher): Result<Unit> {
        var path = "teachers"
        return try {
            requireUserId()
            val cleanName = teacher.fullName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Nama guru wajib diisi." }
            val payload = mapOf(
                "branchId" to AnsBranches.byId(teacher.branchId).id,
                "fullName" to cleanName,
                "roleTitle" to teacher.roleTitle.trim().ifBlank { "Wali Kelas" }.take(60),
                "assignedClass" to teacher.assignedClass.trim().ifBlank { "TK A" }.take(50),
                "specialty" to teacher.specialty.trim().take(80),
                "experienceYears" to teacher.experienceYears.coerceIn(0L, 60L),
                "status" to if (teacher.status == "cuti") "cuti" else "aktif",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (teacher.id.isBlank()) {
                val docRef = db.collection("teachers").document()
                path = docRef.path
                docRef.set(payload + ("createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                val docRef = db.collection("teachers").document(teacher.id)
                path = docRef.path
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTeacher(teacherId: String): Result<Unit> {
        val path = "teachers/$teacherId"
        return try {
            requireUserId()
            db.collection("teachers").document(teacherId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ANNOUNCEMENTS ---
    fun observeAnnouncements(userId: String): Flow<List<Announcement>> =
        db.collection("announcements")
            .snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<Announcement> { it.pinned }.thenByDescending { it.dateStr })
            }
            .logFirestoreErrors(userId, OperationType.LIST, "announcements")

    suspend fun addAnnouncement(item: Announcement): Result<Unit> {
        var path = "announcements"
        return try {
            requireUserId()
            val docRef = db.collection("announcements").document()
            path = docRef.path
            val payload = mapOf(
                "branchId" to if (item.branchId == "all") "all" else AnsBranches.byId(item.branchId).id,
                "title" to item.title.trim().take(120),
                "body" to item.body.trim().take(1000),
                "category" to item.category.takeIf { it in listOf("pengumuman", "lomba", "libur", "agenda") }.orEmpty().ifBlank { "pengumuman" },
                "dateStr" to item.dateStr.trim().ifBlank { AnsFormatters.todayDateStr() }.take(30),
                "authorName" to item.authorName.trim().ifBlank { "Admin Cabang ANS" }.take(80),
                "pinned" to item.pinned,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        val path = "announcements/$id"
        return try {
            requireUserId()
            db.collection("announcements").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CALENDAR EVENTS ---
    fun observeCalendarEvents(userId: String): Flow<List<CalendarEvent>> =
        db.collection("calendar_events")
            .snapshots()
            .map { snap ->
                snap.toObjects(CalendarEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.eventDate }
            }
            .logFirestoreErrors(userId, OperationType.LIST, "calendar_events")

    suspend fun addCalendarEvent(event: CalendarEvent): Result<Unit> {
        var path = "calendar_events"
        return try {
            requireUserId()
            val docRef = db.collection("calendar_events").document()
            path = docRef.path
            val payload = mapOf(
                "branchId" to if (event.branchId == "all") "all" else AnsBranches.byId(event.branchId).id,
                "title" to event.title.trim().take(120),
                "eventDate" to event.eventDate.trim().ifBlank { AnsFormatters.todayDateStr() }.take(20),
                "eventType" to event.eventType.takeIf { it in listOf("kegiatan", "libur", "agenda", "lomba") }.orEmpty().ifBlank { "kegiatan" },
                "timeLabel" to event.timeLabel.trim().take(40),
                "location" to event.location.trim().take(100),
                "description" to event.description.trim().take(400),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCalendarEvent(id: String): Result<Unit> {
        val path = "calendar_events/$id"
        return try {
            requireUserId()
            db.collection("calendar_events").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // Utility to prevent empty Flow warnings
    fun emptyGuard(): Flow<Boolean> = flow { emit(true) }
}
