package com.example.data.model

enum class HalaqahCategory(val label: String) {
    HAFALAN("Hafalan Al-Qur'an"),
    TILAWAH("Tilawah Al-Qur'an"),
    KALIGRAFI_ARAB("Kaligrafi & Bahasa Arab")
}

enum class HalaqahLevel(
    val displayName: String,
    val shortName: String,
    val category: HalaqahCategory,
    val orderIndex: Int
) {
    JUZ_30("Halaqah Juz 30", "Juz 30", HalaqahCategory.HAFALAN, 1),
    JUZ_1("Halaqah Juz 1", "Juz 1", HalaqahCategory.HAFALAN, 2),
    JUZ_29("Halaqah Juz 29", "Juz 29", HalaqahCategory.HAFALAN, 3),
    DUA_JUZ("Halaqah 2 Juz", "2 Juz", HalaqahCategory.HAFALAN, 4),
    TIGA_JUZ("Halaqah 3 Juz", "3 Juz", HalaqahCategory.HAFALAN, 5),
    TIGA_JUZ_PLUS("Halaqah 3 Juz+", "3 Juz+", HalaqahCategory.HAFALAN, 6),
    TILAWAH("Halaqah Tilawah", "Tilawah", HalaqahCategory.TILAWAH, 7),
    KALIGRAFI_ARAB("Halaqah Kaligrafi & Bahasa Arab", "Kaligrafi & Arab", HalaqahCategory.KALIGRAFI_ARAB, 8);

    companion object {
        fun fromString(raw: String): HalaqahLevel {
            val cleaned = raw.trim()
            return entries.firstOrNull {
                it.name.equals(cleaned, ignoreCase = true) ||
                    it.displayName.equals(cleaned, ignoreCase = true) ||
                    it.shortName.equals(cleaned, ignoreCase = true)
            } ?: JUZ_30
        }
    }
}

enum class AttendanceStatus(val label: String, val code: String) {
    HADIR("Hadir", "H"),
    SAKIT("Sakit", "S"),
    IZIN("Izin", "I"),
    ALPA("Alpa", "A");

    companion object {
        fun fromString(raw: String): AttendanceStatus =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) } ?: HADIR
    }
}

enum class HafalanIndicator(val label: String, val score: Int) {
    TIDAK_LANCAR("Tidak Lancar", 1),
    LANCAR("Lancar", 2),
    LANCAR_SEKALI("Lancar Sekali", 3);

    companion object {
        fun fromString(raw: String): HafalanIndicator? =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) }
    }
}

enum class HafalanNote(val label: String) {
    ULANG("Ulang/Hafal Lagi"),
    LANCARKAN("Lancarkan"),
    LANJUT("Lanjut");

    companion object {
        fun fromString(raw: String): HafalanNote? =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) }
    }
}

enum class TilawahLevel(val label: String, val score: Int) {
    TIDAK_BISA("Tidak Bisa", 1),
    KURANG_BISA("Kurang Bisa", 2),
    BISA("Bisa", 3),
    PANDAI("Pandai", 4);

    companion object {
        fun fromString(raw: String): TilawahLevel? =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) }
    }
}

enum class KaligrafiLevel(val label: String, val score: Int) {
    KURANG("Kurang", 1),
    BISA("Bisa", 2),
    SANGAT_BISA("Sangat Bisa", 3);

    companion object {
        fun fromString(raw: String): KaligrafiLevel? =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) }
    }
}

enum class AdabLevel(val label: String, val score: Int) {
    TIDAK_BAIK("Tidak Baik", 1),
    KURANG_BAIK("Kurang Baik", 2),
    BAIK("Baik", 3);

    companion object {
        fun fromString(raw: String): AdabLevel? =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) }
    }
}

enum class ReportPeriod(val label: String, val monthsCount: Int) {
    BULANAN("Bulanan (1 Bulan)", 1),
    SEMESTER("Semester (6 Bulan)", 6)
}
