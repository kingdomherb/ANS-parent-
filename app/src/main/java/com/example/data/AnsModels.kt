package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val role: String = "parent",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val userId: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val fullName: String = "",
    val nis: String = "",
    val className: String = "TK A - Al-Fatih",
    val homeroomTeacher: String = "",
    val gender: String = "L",
    val birthDate: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val parentEmail: String = "",
    val photoUri: String = "",
    val address: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val className: String = "",
    val dateStr: String = "",
    val monthKey: String = "",
    val status: String = "hadir",
    val checkInTime: String = "",
    val checkOutTime: String = "",
    val lateMinutes: Long = 0L,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TahfidzRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val surahName: String = "",
    val ayatRange: String = "",
    val recordType: String = "hafalan",
    val quality: String = "mumtaz",
    val progressPercent: Long = 0L,
    val teacherNote: String = "",
    val dateStr: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val dateStr: String = "",
    val mealStatus: String = "habis",
    val mealMenu: String = "",
    val napDuration: String = "",
    val napQuality: String = "nyenyak",
    val toiletTraining: String = "mandiri",
    val activitySummary: String = "",
    val mood: String = "ceria",
    val teacherNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invoice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val title: String = "",
    val category: String = "spp",
    val monthLabel: String = "",
    val amountRupiah: Long = 0L,
    val dueDate: String = "",
    val status: String = "belum_lunas",
    val paymentMethod: String = "",
    val paymentRef: String = "",
    val paidAtStr: String = "",
    val proofNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchoolNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val title: String = "",
    val message: String = "",
    val category: String = "pengumuman",
    val readFlag: Boolean = false,
    val dateStr: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Teacher(
    @DocumentId val id: String = "",
    val branchId: String = AnsBranches.PANCASILA.id,
    val fullName: String = "",
    val roleTitle: String = "",
    val assignedClass: String = "",
    val specialty: String = "",
    val experienceYears: Long = 0L,
    val status: String = "aktif",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val branchId: String = "all",
    val title: String = "",
    val body: String = "",
    val category: String = "pengumuman",
    val dateStr: String = "",
    val authorName: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CalendarEvent(
    @DocumentId val id: String = "",
    val branchId: String = "all",
    val title: String = "",
    val eventDate: String = "",
    val eventType: String = "kegiatan",
    val timeLabel: String = "",
    val location: String = "",
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
