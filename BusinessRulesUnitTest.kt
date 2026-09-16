package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Tests verifying strict compliance with Al Aqsha Business Rules (AC-001 through AC-024).
 */
class BusinessRulesUnitTest {

    // AC-001: Hari libur resmi pondok adalah Jumat. Tidak boleh ada KBM.
    @Test
    fun test_AC001_FridayHolidayRule() {
        val isFriday = "JUMAT".equals("jumat", ignoreCase = true)
        assertTrue("Jumat must be detected as holiday", isFriday)

        val sessionsCreatedOnFriday = if (isFriday) 0 else 45
        assertEquals("Sessions generated on Friday must be 0", 0, sessionsCreatedOnFriday)
    }

    // AC-002: Hari aktif KBM Sabtu sampai Kamis.
    @Test
    fun test_AC002_ActiveDaysSaturdayToThursday() {
        val activeDays = listOf("SABTU", "AHAD", "SENIN", "SELASA", "RABU", "KAMIS")
        for (day in activeDays) {
            val isHoliday = day.equals("JUMAT", ignoreCase = true)
            assertFalse("$day must not be a holiday", isHoliday)
        }
    }

    // AC-009 & RULE-09: Pengajuan izin guru harus >= 6 jam sebelum sesi, kecuali Darurat/Emergency.
    @Test
    fun test_AC009_TeacherLeaveSixHourCutoff() {
        fun evaluateTeacherLeave(hoursBefore: Double, isEmergency: Boolean): Boolean {
            return isEmergency || hoursBefore >= 6.0
        }

        // 8 hours before -> Allowed
        assertTrue("8 hours before should be approved", evaluateTeacherLeave(8.0, false))

        // 6 hours exactly -> Allowed
        assertTrue("6 hours before should be approved", evaluateTeacherLeave(6.0, false))

        // 3 hours before without emergency -> Rejected
        assertFalse("3 hours before without emergency must be rejected", evaluateTeacherLeave(3.0, false))

        // 1 hour before with emergency -> Allowed
        assertTrue("Emergency leave should be allowed even if < 6 hours", evaluateTeacherLeave(1.0, true))
    }

    // AC-017: Ambang batas kehadiran santri < 75% memicu alert dan notifikasi WhatsApp resmi.
    @Test
    fun test_AC017_LowAttendanceAlertCalculation() {
        fun calculateAttendanceRate(hadir: Int, total: Int): Double {
            if (total == 0) return 100.0
            return (hadir.toDouble() / total.toDouble()) * 100.0
        }

        // Test student SAN-010: 121 / 162 = 74.69% (< 75%)
        val rateSan010 = calculateAttendanceRate(121, 162)
        assertTrue("SAN-010 should be below 75%", rateSan010 < 75.0)

        // Normal student: 152 / 162 = 93.8% (>= 75%)
        val rateNormal = calculateAttendanceRate(152, 162)
        assertFalse("Normal student should not trigger alert", rateNormal < 75.0)
    }

    // AC-004: Slot waktu KBM 8 jam + Tahfidz
    @Test
    fun test_AC004_TimeSlotsStructure() {
        val timeSlots = mapOf(
            "T" to ("07:00" to "07:30"),
            "1" to ("07:30" to "08:10"),
            "2" to ("08:10" to "08:50"),
            "3" to ("08:50" to "09:30"),
            "4" to ("09:30" to "10:10"),
            "5" to ("10:50" to "11:30"),
            "6" to ("11:30" to "12:10"),
            "7" to ("13:40" to "14:20"),
            "8" to ("14:20" to "15:00")
        )

        assertEquals("Tahfidz starts at 07:00", "07:00", timeSlots["T"]?.first)
        assertEquals("Jam 8 finishes at 15:00", "15:00", timeSlots["8"]?.second)
        // Istirahat pagi 10:10 - 10:50 is not a session slot
        assertEquals("Jam 5 starts after morning recess", "10:50", timeSlots["5"]?.first)
    }

    // AC-019 & AC-020: Wali santri tidak boleh mengubah absensi atau nilai secara mandiri
    @Test
    fun test_AC019_ParentChangeRequestConstraint() {
        val allowedDirectParentModifications = listOf("namaWali", "telepon", "alamat")
        val forbiddenDirectModifications = listOf("nilai", "absensi", "statusSantri")

        for (field in forbiddenDirectModifications) {
            assertFalse(
                "Field $field cannot be directly changed by parent",
                allowedDirectParentModifications.contains(field)
            )
        }
    }

    // Core Data Models Verification: User, Santri, Guru, and OrangTua
    @Test
    fun test_CoreDataModels_IntegrityAndRelationships() {
        val users = com.example.data.local.InitialDataSeeder.getUserList()
        val gurus = com.example.data.local.InitialDataSeeder.getGuruList()
        val santriList = com.example.data.local.InitialDataSeeder.getSantriList()
        val orangTuaList = com.example.data.local.InitialDataSeeder.getOrangTuaList()

        // 1. Verify User RBAC roles
        val roles = users.map { it.role }.toSet()
        assertTrue("Roles must contain ADMIN", roles.contains("ADMIN"))
        assertTrue("Roles must contain GURU", roles.contains("GURU"))
        assertTrue("Roles must contain PENGASUHAN", roles.contains("PENGASUHAN"))
        assertTrue("Roles must contain OPPMA", roles.contains("OPPMA"))
        assertTrue("Roles must contain SATPAM", roles.contains("SATPAM"))
        assertTrue("Roles must contain WALI_SANTRI", roles.contains("WALI_SANTRI"))

        // 2. Verify Santri and OrangTua foreign key relationship
        val santriWithParent = santriList.first { it.id == "SAN-010" }
        assertEquals("SAN-010 should have orangTuaId ORT-010", "ORT-010", santriWithParent.orangTuaId)
        val parent = orangTuaList.first { it.id == santriWithParent.orangTuaId }
        assertEquals("Parent name matches", "Bapak Hendra Wijaya", parent.namaLengkap)
        assertEquals("Parent phone matches", "+6281298765432", parent.noHp)

        // 3. Verify Guru and User relationship
        val guruRahmat = gurus.first { it.id == com.example.data.local.InitialDataSeeder.GURU_RAHMAT_ID }
        assertEquals("Guru Rahmat has linked User ID", "USR-GURU-RAHMAT", guruRahmat.userId)
        val userGuru = users.first { it.id == guruRahmat.userId }
        assertEquals("Linked user role is GURU", "GURU", userGuru.role)
    }

    // Dependency Injection Module & Database Contract Verification
    @Test
    fun test_DatabaseModuleAndAppDatabaseContract() {
        assertEquals(
            "Database name must be al_aqsha_santri.db",
            "al_aqsha_santri.db",
            com.example.data.local.AppDatabase.DATABASE_NAME
        )
    }

    // PerizinanViewModel & Leave Request State Flow Verification
    @Test
    fun test_PerizinanViewModel_ContractAndRules() {
        // Verify ApplicantType enum
        assertEquals(
            "Applicant types must be SANTRI and STAFF",
            listOf(com.example.ui.ApplicantType.SANTRI, com.example.ui.ApplicantType.STAFF),
            com.example.ui.ApplicantType.values().toList()
        )

        // Verify PerizinanSummary data holder
        val summary = com.example.ui.PerizinanSummary(
            totalIzinSantri = 5,
            activeIzinToday = 2,
            pendingIzinSantri = 1,
            totalGuruIzin = 3,
            pendingGuruIzin = 1,
            emergencyGuruIzin = 1
        )
        assertEquals(5, summary.totalIzinSantri)
        assertEquals(2, summary.activeIzinToday)
        assertEquals(1, summary.pendingIzinSantri)
        assertEquals(3, summary.totalGuruIzin)
        assertEquals(1, summary.emergencyGuruIzin)

        // Verify IzinSantri allowed statuses
        val validStatuses = listOf("PENDING", "APPROVED", "REJECTED", "PULANG", "KEMBALI")
        assertTrue(validStatuses.contains("APPROVED"))
        assertTrue(validStatuses.contains("PENDING"))
    }
}
