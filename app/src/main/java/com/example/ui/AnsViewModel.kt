package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.AnsBranches
import com.example.data.AnsRepository
import com.example.data.AnsSchoolCatalog
import com.example.data.AttendanceRecord
import com.example.data.CalendarEvent
import com.example.data.DailyReport
import com.example.data.Invoice
import com.example.data.SchoolNotification
import com.example.data.Student
import com.example.data.TahfidzRecord
import com.example.data.Teacher
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.friendlyIndonesianMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AnsViewModel(
    private val repository: AnsRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(repository.isCurrentUserBootstrappedAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _selectedBranchId = MutableStateFlow(AnsBranches.PANCASILA.id)
    val selectedBranchId: StateFlow<String> = _selectedBranchId.asStateFlow()

    private val _selectedStudentId = MutableStateFlow<String?>(null)
    val selectedStudentId: StateFlow<String?> = _selectedStudentId.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            _isAdmin.value = repository.checkAdminMarker(currentUserId)
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.friendlyIndonesianMessage()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow()

    val students: StateFlow<UiState<List<Student>>> =
        _isAdmin.flatMapLatest { admin ->
            repository.observeStudents(currentUserId, isAdminView = admin)
        }.toUiStateFlow()

    val attendance: StateFlow<UiState<List<AttendanceRecord>>> =
        _isAdmin.flatMapLatest { admin ->
            repository.observeAttendance(currentUserId, isAdminView = admin)
        }.toUiStateFlow()

    val tahfidz: StateFlow<UiState<List<TahfidzRecord>>> =
        _isAdmin.flatMapLatest { admin ->
            repository.observeTahfidz(currentUserId, isAdminView = admin)
        }.toUiStateFlow()

    val dailyReports: StateFlow<UiState<List<DailyReport>>> =
        _isAdmin.flatMapLatest { admin ->
            repository.observeDailyReports(currentUserId, isAdminView = admin)
        }.toUiStateFlow()

    val invoices: StateFlow<UiState<List<Invoice>>> =
        _isAdmin.flatMapLatest { admin ->
            repository.observeInvoices(currentUserId, isAdminView = admin)
        }.toUiStateFlow()

    val notifications: StateFlow<UiState<List<SchoolNotification>>> =
        repository.observeNotifications(currentUserId)
            .toUiStateFlow()

    val teachers: StateFlow<UiState<List<Teacher>>> =
        repository.observeTeachers(currentUserId)
            .map { remote ->
                if (remote.isEmpty()) AnsSchoolCatalog.defaultTeachers
                else {
                    // Overlay remote teachers with defaults so every branch always displays up to date roster
                    val remoteByBranch = remote.groupBy { it.branchId }
                    AnsBranches.ALL.flatMap { branch ->
                        remoteByBranch[branch.id]?.takeIf { it.isNotEmpty() }
                            ?: AnsSchoolCatalog.teachersForBranch(branch.id)
                    }
                }
            }
            .toUiStateFlow(initial = UiState.Success(AnsSchoolCatalog.defaultTeachers))

    val announcements: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements(currentUserId)
            .map { remote ->
                (remote + AnsSchoolCatalog.defaultAnnouncements)
                    .sortedWith(compareByDescending<Announcement> { it.pinned }.thenByDescending { it.dateStr })
            }
            .toUiStateFlow(initial = UiState.Success(AnsSchoolCatalog.defaultAnnouncements))

    val calendarEvents: StateFlow<UiState<List<CalendarEvent>>> =
        repository.observeCalendarEvents(currentUserId)
            .map { remote ->
                (remote + AnsSchoolCatalog.defaultCalendarEvents).sortedBy { it.eventDate }
            }
            .toUiStateFlow(initial = UiState.Success(AnsSchoolCatalog.defaultCalendarEvents))

    fun selectBranch(branchId: String) {
        _selectedBranchId.value = AnsBranches.byId(branchId).id
    }

    fun selectStudent(studentId: String?) {
        _selectedStudentId.value = studentId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun runMutation(successMessage: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = block()
                res.onSuccess {
                    _feedbackMessage.value = successMessage
                }.onFailure { err ->
                    _feedbackMessage.value = err.friendlyIndonesianMessage()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _feedbackMessage.value = e.friendlyIndonesianMessage()
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun saveUserProfile(fullName: String, email: String, phoneNumber: String, branchId: String) {
        runMutation("Profil orang tua berhasil disimpan.") {
            repository.saveUserProfile(fullName, email, phoneNumber, branchId)
        }
        _selectedBranchId.value = AnsBranches.byId(branchId).id
    }

    fun saveStudent(student: Student) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val result = repository.saveStudent(student)
                result.onSuccess { id ->
                    _selectedStudentId.value = id
                    _selectedBranchId.value = student.branchId
                    _feedbackMessage.value = "Data ananda ${student.fullName} berhasil disimpan."
                }.onFailure { err ->
                    _feedbackMessage.value = err.friendlyIndonesianMessage()
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun deleteStudent(studentId: String) {
        runMutation("Data siswa berhasil dihapus.") {
            repository.deleteStudent(studentId)
        }
    }

    fun addAttendance(record: AttendanceRecord) {
        runMutation("Absensi ${record.studentName} berhasil dicatat.") {
            repository.addAttendance(record)
        }
    }

    fun deleteAttendance(recordId: String) {
        runMutation("Catatan absensi dihapus.") {
            repository.deleteAttendance(recordId)
        }
    }

    fun addTahfidz(record: TahfidzRecord) {
        runMutation("Catatan tahfidz QS. ${record.surahName} disimpan.") {
            repository.addTahfidz(record)
        }
    }

    fun deleteTahfidz(recordId: String) {
        runMutation("Catatan tahfidz dihapus.") {
            repository.deleteTahfidz(recordId)
        }
    }

    fun addDailyReport(report: DailyReport) {
        runMutation("Daily Report PAUD berhasil disimpan.") {
            repository.addDailyReport(report)
        }
    }

    fun deleteDailyReport(reportId: String) {
        runMutation("Daily Report dihapus.") {
            repository.deleteDailyReport(reportId)
        }
    }

    fun addInvoice(invoice: Invoice) {
        runMutation("Tagihan ${invoice.title} berhasil dibuat.") {
            repository.addInvoice(invoice)
        }
    }

    fun submitPaymentProof(invoiceId: String, method: String, ref: String, note: String) {
        runMutation("Bukti pembayaran dikirim. Menunggu verifikasi admin cabang.") {
            repository.submitPaymentProof(invoiceId, method, ref, note)
        }
    }

    fun markInvoicePaid(invoiceId: String) {
        runMutation("Tagihan ditandai LUNAS.") {
            repository.markInvoiceVerifiedPaid(invoiceId)
        }
    }

    fun deleteInvoice(invoiceId: String) {
        runMutation("Tagihan dihapus.") {
            repository.deleteInvoice(invoiceId)
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }

    fun saveTeacher(teacher: Teacher) {
        runMutation("Data guru ${teacher.fullName} berhasil disimpan.") {
            repository.saveTeacher(teacher)
        }
    }

    fun deleteTeacher(teacherId: String) {
        runMutation("Data guru dihapus.") {
            repository.deleteTeacher(teacherId)
        }
    }

    fun seedBranchTeachersIfAdmin(branchId: String) {
        val defaults = AnsSchoolCatalog.teachersForBranch(branchId)
        runMutation("5 guru cabang ${AnsBranches.byId(branchId).shortName} disinkronkan.") {
            var lastResult: Result<Unit> = Result.success(Unit)
            for (t in defaults) {
                lastResult = repository.saveTeacher(t.copy(id = ""))
                if (lastResult.isFailure) return@runMutation lastResult
            }
            lastResult
        }
    }

    fun addAnnouncement(item: Announcement) {
        runMutation("Pengumuman berhasil diterbitkan.") {
            repository.addAnnouncement(item)
        }
    }

    fun deleteAnnouncement(id: String) {
        runMutation("Pengumuman dihapus.") {
            repository.deleteAnnouncement(id)
        }
    }

    fun addCalendarEvent(event: CalendarEvent) {
        runMutation("Agenda kalender berhasil ditambahkan.") {
            repository.addCalendarEvent(event)
        }
    }

    fun deleteCalendarEvent(id: String) {
        runMutation("Agenda kalender dihapus.") {
            repository.deleteCalendarEvent(id)
        }
    }
}
