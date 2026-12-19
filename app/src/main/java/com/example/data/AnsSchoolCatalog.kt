package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AnsBranch(
    val id: String,
    val name: String,
    val shortName: String,
    val address: String,
    val operationalHours: String,
    val classes: List<String>
)

object AnsBranches {
    val PANCASILA = AnsBranch(
        id = "pancasila",
        name = "ANS Pancasila",
        shortName = "Pancasila",
        address = "Jl. Pancasila No. 18, Pontianak",
        operationalHours = "07.00 - 16.00 WIB",
        classes = listOf("Playgroup Ar-Rahman", "TK A - Al-Fatih", "TK B - An-Nur", "Tahfidz Sore")
    )

    val BLKI = AnsBranch(
        id = "blki",
        name = "ANS BLKI",
        shortName = "BLKI",
        address = "Kawasan BLKI Blok B No. 7",
        operationalHours = "07.00 - 16.00 WIB",
        classes = listOf("Playgroup Al-Kautsar", "TK A - As-Salam", "TK B - Al-Ikhlas", "Tahfidz Sore")
    )

    val PANGLIMA_AIM = AnsBranch(
        id = "panglima_aim",
        name = "ANS Panglima Aim",
        shortName = "Panglima Aim",
        address = "Jl. Panglima Aim No. 42",
        operationalHours = "07.00 - 16.00 WIB",
        classes = listOf("Playgroup Al-Hidayah", "TK A - Ar-Rasyid", "TK B - Al-Amin", "Tahfidz Sore")
    )

    val KOTA_BARU = AnsBranch(
        id = "kota_baru",
        name = "ANS Kota Baru",
        shortName = "Kota Baru",
        address = "Jl. Kota Baru Indah No. 11",
        operationalHours = "07.00 - 16.00 WIB",
        classes = listOf("Playgroup Az-Zahra", "TK A - Al-Falah", "TK B - Al-Furqan", "Tahfidz Sore")
    )

    val ALL: List<AnsBranch> = listOf(PANCASILA, BLKI, PANGLIMA_AIM, KOTA_BARU)

    fun byId(id: String): AnsBranch = ALL.firstOrNull { it.id == id } ?: PANCASILA

    fun displayName(id: String): String =
        if (id == "all") "Semua Cabang" else byId(id).name
}

/**
 * 5 Guru resmi per masing-masing cabang (total 20 guru).
 * Digunakan sebagai katalog awal sekolah dan disinkronkan dengan pembaruan Admin di Firestore.
 */
object AnsSchoolCatalog {
    const val ADMIN_EMAIL = "arezlapez30@gmail.com"

    val defaultTeachers: List<Teacher> = listOf(
        // 1. Cabang Pancasila (5 Guru)
        Teacher("t_pan_1", "pancasila", "Ustadzah Siti Aminah, S.Pd.", "Kepala Cabang & Wali Kelas", "TK B - An-Nur", "Parenting & Karakter Islami", 9, "aktif"),
        Teacher("t_pan_2", "pancasila", "Ustadzah Nurul Hidayah, S.Pd.I", "Wali Kelas TK A", "TK A - Al-Fatih", "Sentra Persiapan & Calistung", 6, "aktif"),
        Teacher("t_pan_3", "pancasila", "Ustadz Ahmad Fauzan, Al-Hafidz", "Koordinator Tahfidz", "Tahfidz Sore", "Tahfidz Juz 30 & Tahsin", 7, "aktif"),
        Teacher("t_pan_4", "pancasila", "Ustadzah Rina Kartika, S.Pd.", "Wali Kelas Playgroup", "Playgroup Ar-Rahman", "Motorik Halus & Toilet Training", 5, "aktif"),
        Teacher("t_pan_5", "pancasila", "Ustadzah Dewi Lestari, S.Psi.", "Guru Pendamping & BK PAUD", "TK A - Al-Fatih", "Tumbuh Kembang Anak", 4, "aktif"),

        // 2. Cabang BLKI (5 Guru)
        Teacher("t_blki_1", "blki", "Ustadzah Khadijah Rahma, S.Pd.", "Kepala Cabang & Wali Kelas", "TK B - Al-Ikhlas", "Manajemen PAUD Islami", 8, "aktif"),
        Teacher("t_blki_2", "blki", "Ustadz Muhammad Yusuf, S.Pd.I", "Koordinator Tahfidz", "Tahfidz Sore", "Murojaah & Tilawati", 6, "aktif"),
        Teacher("t_blki_3", "blki", "Ustadzah Fitriani Putri, S.Pd.", "Wali Kelas TK A", "TK A - As-Salam", "Sentra Balok & Kreativitas", 5, "aktif"),
        Teacher("t_blki_4", "blki", "Ustadzah Maya Sari, S.Pd.", "Wali Kelas Playgroup", "Playgroup Al-Kautsar", "Stimulasi Sensorik", 4, "aktif"),
        Teacher("t_blki_5", "blki", "Ustadzah Aisyah Zahra, S.Pd.", "Guru Sentra Ibadah", "TK B - Al-Ikhlas", "Adab Harian & Doa Pilihan", 5, "aktif"),

        // 3. Cabang Panglima Aim (5 Guru)
        Teacher("t_aim_1", "panglima_aim", "Ustadzah Fatimah Azzahra, S.Pd.", "Kepala Cabang & Wali Kelas", "TK B - Al-Amin", "Kurikulum Merdeka PAUD", 10, "aktif"),
        Teacher("t_aim_2", "panglima_aim", "Ustadzah Laila Maghfiroh, S.Pd.I", "Wali Kelas TK A", "TK A - Ar-Rasyid", "Bahasa & Bercerita Islami", 6, "aktif"),
        Teacher("t_aim_3", "panglima_aim", "Ustadz Bilal Ramadhan, Al-Hafidz", "Koordinator Tahfidz", "Tahfidz Sore", "Hafalan Juz 30 & Adzan", 5, "aktif"),
        Teacher("t_aim_4", "panglima_aim", "Ustadzah Nisa Amelia, S.Pd.", "Wali Kelas Playgroup", "Playgroup Al-Hidayah", "Motorik Kasar & Senam Ceria", 4, "aktif"),
        Teacher("t_aim_5", "panglima_aim", "Ustadzah Hana Pertiwi, S.Pd.", "Guru Sentra Seni", "TK A - Ar-Rasyid", "Melukis & Kriya Anak", 3, "aktif"),

        // 4. Cabang Kota Baru (5 Guru)
        Teacher("t_kb_1", "kota_baru", "Ustadzah Halimah Sa'diyah, S.Pd.", "Kepala Cabang & Wali Kelas", "TK B - Al-Furqan", "Pengembangan Bahasa & Sains", 9, "aktif"),
        Teacher("t_kb_2", "kota_baru", "Ustadz Ridwan Hakim, S.Pd.I", "Koordinator Tahfidz", "Tahfidz Sore", "Tahfidz & Iqro'", 7, "aktif"),
        Teacher("t_kb_3", "kota_baru", "Ustadzah Salma Nabila, S.Pd.", "Wali Kelas TK A", "TK A - Al-Falah", "Sentra Bahan Alam", 5, "aktif"),
        Teacher("t_kb_4", "kota_baru", "Ustadzah Tari Wulandari, S.Pd.", "Wali Kelas Playgroup", "Playgroup Az-Zahra", "Kemandirian & Toilet Training", 4, "aktif"),
        Teacher("t_kb_5", "kota_baru", "Ustadzah Zakia Munawaroh, S.Pd.", "Guru Pendamping Ibadah", "TK B - Al-Furqan", "Praktik Wudhu & Sholat Dhuha", 6, "aktif")
    )

    val defaultAnnouncements: List<Announcement> = listOf(
        Announcement(
            id = "ann_def_1",
            branchId = "all",
            title = "Festival Tahfidz & Mewarnai ANS Islamic School",
            body = "Mengundang seluruh ananda dari Cabang Pancasila, BLKI, Panglima Aim, dan Kota Baru untuk mengikuti lomba hafalan surat pendek, adzan cilik, dan mewarnai kaligrafi.",
            category = "lomba",
            dateStr = "2026-12-26",
            authorName = "Panitia Pusat ANS",
            pinned = true
        ),
        Announcement(
            id = "ann_def_2",
            branchId = "all",
            title = "Pembagian Laporan Semester & Parenting Day",
            body = "Ayah dan Bunda diharapkan hadir sesuai jadwal kelas masing-masing untuk berdiskusi mengenai perkembangan tahfidz, motorik, dan karakter ananda.",
            category = "agenda",
            dateStr = "2026-12-29",
            authorName = "Kepala Sekolah Pusat",
            pinned = false
        ),
        Announcement(
            id = "ann_def_3",
            branchId = "all",
            title = "Libur Akhir Tahun Ajaran Semester Ganjil",
            body = "Kegiatan belajar mengajar libur mulai 30 Desember 2026 hingga 3 Januari 2027. Masuk kembali hari Senin, 4 Januari 2027 dengan seragam olahraga.",
            category = "libur",
            dateStr = "2026-12-30",
            authorName = "Bagian Akademik ANS",
            pinned = false
        )
    )

    val defaultCalendarEvents: List<CalendarEvent> = listOf(
        CalendarEvent("ev_def_1", "all", "Senam Ceria & Sholat Dhuha Bersama", "2026-12-21", "kegiatan", "07.30 - 09.00", "Halaman Masing-masing Cabang", "Memakai baju olahraga ANS dan membawa botol minum."),
        CalendarEvent("ev_def_2", "all", "Lomba Hafalan Juz 30 & Mewarnai", "2026-12-26", "lomba", "08.00 - 12.00", "Aula ANS Pancasila", "Terbuka untuk seluruh siswa dari 4 cabang."),
        CalendarEvent("ev_def_3", "all", "Parenting Day & Rapor Semester", "2026-12-29", "agenda", "08.30 - 11.30", "Ruang Kelas Masing-masing", "Konsultasi perkembangan anak bersama wali kelas."),
        CalendarEvent("ev_def_4", "all", "Libur Semester Ganjil", "2026-12-30", "libur", "Seharian", "Semua Cabang", "Selamat berlibur bersama keluarga tercinta.")
    )

    val surahJuz30: List<String> = listOf(
        "Al-Fatihah", "An-Nas", "Al-Falaq", "Al-Ikhlas", "Al-Lahab",
        "An-Nasr", "Al-Kafirun", "Al-Kautsar", "Al-Ma'un", "Quraisy",
        "Al-Fil", "Al-Humazah", "Al-Asr", "At-Takatsur", "Al-Qari'ah",
        "Al-Adiyat", "Az-Zalzalah", "Al-Bayyinah", "Al-Qadr", "Al-Alaq",
        "At-Tin", "Al-Insyirah", "Ad-Dhuha", "Al-Lail", "Asy-Syams",
        "Al-Balad", "Al-Fajr", "Al-Ghasyiyah", "Al-A'la", "At-Tariq",
        "Al-Buruj", "Al-Insyiqaq", "Al-Mutaffifin", "Al-Infitar",
        "At-Takwir", "Abasa", "An-Nazi'at", "An-Naba'"
    )

    fun teachersForBranch(branchId: String): List<Teacher> =
        defaultTeachers.filter { it.branchId == branchId }
}

object AnsFormatters {
    private val rupiahLocale = Locale.Builder().setLanguage("id").setRegion("ID").build()

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(rupiahLocale)
        return "Rp ${formatter.format(amount)}"
    }

    fun todayDateStr(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentMonthKey(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    fun currentMonthLabel(): String =
        SimpleDateFormat("MMMM yyyy", rupiahLocale).format(Date())

    fun statusAttendanceLabel(code: String): String = when (code) {
        "hadir" -> "Hadir"
        "izin" -> "Izin"
        "sakit" -> "Sakit"
        "alfa" -> "Alfa"
        else -> code.replaceFirstChar { it.uppercase() }
    }

    fun tahfidzQualityLabel(code: String): String = when (code) {
        "mumtaz" -> "Mumtaz (Sangat Baik)"
        "jayyid_jiddan" -> "Jayyid Jiddan (Baik Sekali)"
        "jayyid" -> "Jayyid (Baik)"
        "perlu_bimbingan" -> "Perlu Bimbingan"
        else -> code
    }

    fun mealStatusLabel(code: String): String = when (code) {
        "habis" -> "Habis"
        "setengah" -> "Setengah"
        "sedikit" -> "Sedikit"
        "tidak_makan" -> "Tidak Makan"
        else -> code
    }

    fun napQualityLabel(code: String): String = when (code) {
        "nyenyak" -> "Nyenyak"
        "cukup" -> "Cukup"
        "tidak_tidur" -> "Tidak Tidur"
        else -> code
    }

    fun toiletTrainingLabel(code: String): String = when (code) {
        "mandiri" -> "Mandiri"
        "dibantu" -> "Dibantu"
        "belum" -> "Belum"
        else -> code
    }

    fun moodLabel(code: String): String = when (code) {
        "ceria" -> "Ceria"
        "tenang" -> "Tenang"
        "rewel" -> "Rewel"
        "mengantuk" -> "Mengantuk"
        else -> code
    }

    fun invoiceStatusLabel(code: String): String = when (code) {
        "lunas" -> "Lunas"
        "menunggu_verifikasi" -> "Menunggu Verifikasi"
        else -> "Belum Lunas"
    }

    fun invoiceCategoryLabel(code: String): String = when (code) {
        "spp" -> "SPP Bulanan"
        "kegiatan" -> "Uang Kegiatan"
        "seragam" -> "Seragam"
        "buku" -> "Buku & Modul"
        else -> code
    }

    fun announcementCategoryLabel(code: String): String = when (code) {
        "lomba" -> "Info Lomba"
        "libur" -> "Libur Sekolah"
        "agenda" -> "Agenda"
        else -> "Pengumuman"
    }

    fun eventTypeLabel(code: String): String = when (code) {
        "lomba" -> "Lomba"
        "libur" -> "Libur"
        "agenda" -> "Agenda"
        else -> "Kegiatan"
    }
}
