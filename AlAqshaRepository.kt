package com.example.data.repository

import android.content.Context
import com.example.data.local.AlAqshaDao
import com.example.data.local.AppDatabase
import com.example.data.local.InitialDataSeeder
import com.example.data.model.Absensi
import com.example.data.model.AuditLog
import com.example.data.model.BiodataRequest
import com.example.data.model.CatatanSantri
import com.example.data.model.Guru
import com.example.data.model.GuruIzin
import com.example.data.model.GuruWithUser
import com.example.data.model.IzinSantri
import com.example.data.model.Jadwal
import com.example.data.model.Kelas
import com.example.data.model.LedgerAkhlak
import com.example.data.model.LedgerUnit
import com.example.data.model.MataPelajaran
import com.example.data.model.Nilai
import com.example.data.model.OrangTua
import com.example.data.model.OrangTuaWithSantri
import com.example.data.model.Santri
import com.example.data.model.SantriWithOrangTua
import com.example.data.model.SesiKbm
import com.example.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AlAqshaRepository(
    private val dao: AlAqshaDao,
    private val context: Context
) {

    init {
        // Seed database if empty
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabaseIfNeeded()
        }
    }

    private suspend fun seedDatabaseIfNeeded() {
        val existingSantri = dao.getAllSantri().first()
        if (existingSantri.isEmpty()) {
            val today = InitialDataSeeder.getTodayDate()
            dao.insertUsers(InitialDataSeeder.getUserList())
            dao.insertOrangTuaList(InitialDataSeeder.getOrangTuaList())
            dao.insertKelas(InitialDataSeeder.getKelasList())
            dao.insertGuru(InitialDataSeeder.getGuruList())
            dao.insertMapel(InitialDataSeeder.getMapelList())
            val santriList = InitialDataSeeder.getSantriList()
            dao.insertSantri(santriList)
            dao.insertJadwal(InitialDataSeeder.getJadwalList())
            dao.insertSesi(InitialDataSeeder.getSesiList(today))
            dao.insertIzinSantriList(InitialDataSeeder.getIzinSantriList(today))
            InitialDataSeeder.getGuruIzinList(today).forEach { dao.insertGuruIzin(it) }

            // Pre-seed absensi for the open session
            val initialAbsensi = InitialDataSeeder.getInitialAbsensi("SESI-$today-1", santriList)
            dao.insertAbsensiList(initialAbsensi)

            dao.insertNilaiList(InitialDataSeeder.getNilaiList())
            dao.insertCatatanList(InitialDataSeeder.getCatatanList(today))
            dao.insertLedgerAkhlakList(InitialDataSeeder.getLedgerAkhlakList())
            dao.insertLedgerUnitList(InitialDataSeeder.getLedgerUnitList())
            InitialDataSeeder.getAuditLogs(today).forEach { dao.insertAuditLog(it) }
        } else {
            val existingLedger = dao.getAllLedgerAkhlak().first()
            if (existingLedger.isEmpty()) {
                dao.insertLedgerAkhlakList(InitialDataSeeder.getLedgerAkhlakList())
                dao.insertLedgerUnitList(InitialDataSeeder.getLedgerUnitList())
            }
        }
    }

    // --- User & OrangTua ---
    val allUsers: Flow<List<User>> = dao.getAllUsers()
    val allOrangTua: Flow<List<OrangTua>> = dao.getAllOrangTua()

    suspend fun getUserById(id: String): User? = dao.getUserById(id)
    suspend fun getUserByUsername(username: String): User? = dao.getUserByUsername(username)
    fun getUsersByRole(role: String): Flow<List<User>> = dao.getUsersByRole(role)
    suspend fun insertUser(user: User) = dao.insertUser(user)

    suspend fun getOrangTuaById(id: String): OrangTua? = dao.getOrangTuaById(id)
    suspend fun getOrangTuaBySantriId(santriId: String): OrangTua? = dao.getOrangTuaBySantriId(santriId)
    fun observeOrangTuaBySantriId(santriId: String): Flow<OrangTua?> = dao.observeOrangTuaBySantriId(santriId)

    suspend fun getSantriWithOrangTua(santriId: String): SantriWithOrangTua? = dao.getSantriWithOrangTua(santriId)
    suspend fun getOrangTuaWithSantri(orangTuaId: String): OrangTuaWithSantri? = dao.getOrangTuaWithSantri(orangTuaId)
    suspend fun getGuruWithUser(guruId: String): GuruWithUser? = dao.getGuruWithUser(guruId)

    // --- Santri & Kelas ---
    val allSantri: Flow<List<Santri>> = dao.getAllSantri()
    val allGuru: Flow<List<Guru>> = dao.getAllGuru()
    val allKelas: Flow<List<Kelas>> = dao.getAllKelas()
    val allMapel: Flow<List<MataPelajaran>> = dao.getAllMapel()
    val allGuruIzin: Flow<List<GuruIzin>> = dao.getAllGuruIzin()
    val allIzinSantri: Flow<List<IzinSantri>> = dao.getAllIzinSantri()
    val allAuditLogs: Flow<List<AuditLog>> = dao.getAuditLogs()
    val allBiodataRequests: Flow<List<BiodataRequest>> = dao.getAllBiodataRequests()
    val allWhatsAppLogs: Flow<List<com.example.data.model.WhatsAppLog>> = dao.getAllWhatsAppLogs()
    val allConfigs: Flow<List<com.example.data.model.AppConfig>> = dao.getAllConfigs()
    val allJadwal: Flow<List<Jadwal>> = dao.getAllJadwal()
    val allNilai: Flow<List<Nilai>> = dao.getAllNilai()
    val allLedgerAkhlak: Flow<List<LedgerAkhlak>> = dao.getAllLedgerAkhlak()
    val allLedgerUnit: Flow<List<LedgerUnit>> = dao.getAllLedgerUnit()

    fun getLedgerAkhlakBySantri(santriId: String): Flow<List<LedgerAkhlak>> = dao.getLedgerAkhlakBySantri(santriId)
    fun getLedgerUnitBySantri(santriId: String): Flow<List<LedgerUnit>> = dao.getLedgerUnitBySantri(santriId)

    // Admin CRUD Operations
    suspend fun saveGuru(guru: Guru) = dao.insertGuruSingle(guru)
    suspend fun updateGuru(guru: Guru) = dao.updateGuru(guru)
    suspend fun deleteGuru(guru: Guru) = dao.deleteGuru(guru)

    suspend fun saveSantri(santri: Santri) = dao.insertSantriSingle(santri)
    suspend fun updateSantri(santri: Santri) = dao.updateSantri(santri)
    suspend fun deleteSantri(santri: Santri) = dao.deleteSantri(santri)

    suspend fun saveJadwal(jadwal: Jadwal) = dao.insertJadwalSingle(jadwal)
    suspend fun updateJadwal(jadwal: Jadwal) = dao.updateJadwal(jadwal)
    suspend fun deleteJadwal(jadwal: Jadwal) = dao.deleteJadwal(jadwal)

    suspend fun updateNilai(nilai: Nilai) = dao.updateNilai(nilai)
    suspend fun deleteNilai(nilai: Nilai) = dao.deleteNilai(nilai)

    suspend fun saveLedgerAkhlak(ledger: LedgerAkhlak) = dao.insertLedgerAkhlak(ledger)
    suspend fun updateLedgerAkhlak(ledger: LedgerAkhlak) = dao.updateLedgerAkhlak(ledger)
    suspend fun deleteLedgerAkhlak(ledger: LedgerAkhlak) = dao.deleteLedgerAkhlak(ledger)

    suspend fun saveLedgerUnit(ledger: LedgerUnit) = dao.insertLedgerUnit(ledger)
    suspend fun updateLedgerUnit(ledger: LedgerUnit) = dao.updateLedgerUnit(ledger)
    suspend fun deleteLedgerUnit(ledger: LedgerUnit) = dao.deleteLedgerUnit(ledger)

    fun getSantriByKelas(kelasId: String): Flow<List<Santri>> = dao.getSantriByKelas(kelasId)

    fun getSesiByTanggal(tanggal: String): Flow<List<SesiKbm>> = dao.getSesiByTanggal(tanggal)

    fun getSesiByGuru(tanggal: String, guruId: String): Flow<List<SesiKbm>> =
        dao.getSesiByTanggalAndGuru(tanggal, guruId)

    fun observeSesiById(sesiId: String): Flow<SesiKbm?> = dao.observeSesiById(sesiId)

    fun getAbsensiBySesi(sesiId: String): Flow<List<Absensi>> = dao.getAbsensiBySesi(sesiId)

    fun getAbsensiBySantri(santriId: String): Flow<List<Absensi>> = dao.getAbsensiBySantri(santriId)

    fun getNilaiBySantri(santriId: String): Flow<List<Nilai>> = dao.getNilaiBySantri(santriId)

    fun getCatatanBySantri(santriId: String): Flow<List<CatatanSantri>> = dao.getCatatanBySantri(santriId)

    // --- Session Generator Engine (AC-001, AC-002, AC-003, AC-004, AC-023) ---
    suspend fun generateSessionsForDate(tanggal: String, hari: String): Pair<Int, String> {
        val upperHari = hari.uppercase()
        // Friday Holiday rule (AC-001): Jumat tidak boleh menghasilkan sesi KBM reguler!
        if (upperHari == "JUMAT" || upperHari == "FRIDAY") {
            dao.insertAuditLog(
                AuditLog(
                    actor = "System:SessionGenerator",
                    action = "GENERATE_SESSION_SKIPPED",
                    entityType = "SesiKbm",
                    entityId = tanggal,
                    detail = "Hari Jumat adalah hari libur KBM reguler. Tidak ada sesi yang dibuat.",
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                )
            )
            return Pair(0, "Hari Jumat adalah Hari Libur Pondok. Sesi KBM reguler ditiadakan.")
        }

        // Active days: Sabtu, Ahad, Senin, Selasa, Rabu, Kamis
        val existingSessions = dao.getSesiByTanggal(tanggal).first()
        if (existingSessions.isNotEmpty()) {
            return Pair(existingSessions.size, "Sesi untuk tanggal $tanggal sudah pernah dibuat (${existingSessions.size} sesi). Idempotent guard aktif.")
        }

        val jadwals: List<Jadwal> = dao.getActiveJadwal().first().filter { it.hari.equals(upperHari, ignoreCase = true) && it.active }
        val newSessions = mutableListOf<SesiKbm>()

        // 8 Jam + Tahfidz specifications:
        // T: 07:00 - 07:30
        // 1: 07:30 - 08:10
        // 2: 08:10 - 08:50
        // 3: 08:50 - 09:30
        // 4: 09:30 - 10:10
        // Istirahat Pagi (10:10 - 10:50) -> BUKAN sesi
        // 5: 10:50 - 11:30
        // 6: 11:30 - 12:10
        // Ishoma (12:10 - 13:40) -> BUKAN sesi
        // 7: 13:40 - 14:20
        // 8: 14:20 - 15:00

        val timeSlots = mapOf(
            "T" to Pair("07:00", "07:30"),
            "1" to Pair("07:30", "08:10"),
            "2" to Pair("08:10", "08:50"),
            "3" to Pair("08:50", "09:30"),
            "4" to Pair("09:30", "10:10"),
            "5" to Pair("10:50", "11:30"),
            "6" to Pair("11:30", "12:10"),
            "7" to Pair("13:40", "14:20"),
            "8" to Pair("14:20", "15:00")
        )

        for (j in jadwals) {
            val (mulai, selesai) = timeSlots[j.jamKode] ?: Pair("07:30", "08:10")
            newSessions.add(
                SesiKbm(
                    id = "SESI-$tanggal-${j.kelasId}-${j.jamKode}",
                    tanggal = tanggal,
                    hari = upperHari,
                    jamKode = j.jamKode,
                    waktuMulai = mulai,
                    waktuSelesai = selesai,
                    kelasId = j.kelasId,
                    mapelId = j.mapelId,
                    guruId = j.guruId,
                    status = "SCHEDULED"
                )
            )
        }

        if (newSessions.isNotEmpty()) {
            dao.insertSesi(newSessions)
        }

        val now = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        dao.insertAuditLog(
            AuditLog(
                actor = "System:SessionGenerator",
                action = "GENERATE_SESSION",
                entityType = "SesiKbm",
                entityId = tanggal,
                detail = "Membuat ${newSessions.size} sesi KBM untuk hari $upperHari ($tanggal)",
                timestamp = now
            )
        )

        return Pair(newSessions.size, "Berhasil membuat ${newSessions.size} sesi KBM untuk hari $upperHari ($tanggal).")
    }

    // --- WhatsApp Notification Service & Low Attendance Alert (<75%) (AC-017, AC-018) ---
    suspend fun sendWhatsAppNotification(
        recipient: String,
        phoneNumber: String,
        santriName: String,
        messageType: String,
        content: String
    ) {
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val log = com.example.data.model.WhatsAppLog(
            recipient = recipient,
            phoneNumber = phoneNumber,
            santriName = santriName,
            messageType = messageType,
            content = content,
            status = "SENT",
            timestamp = now,
            providerResponse = "HTTP 200 OK: wa_msg_${System.currentTimeMillis()}"
        )
        dao.insertWhatsAppLog(log)

        dao.insertAuditLog(
            AuditLog(
                actor = "System:WhatsAppAdapter",
                action = "SEND_WHATSAPP",
                entityType = "WhatsAppLog",
                entityId = log.id,
                detail = "Kirim notifikasi $messageType ke $recipient ($phoneNumber): ${santriName}",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )
    }

    // Run Monthly Low Attendance Scan (<75%)
    suspend fun runLowAttendanceScan(bulanNama: String = "September 2026"): List<String> {
        val santriList = dao.getAllSantri().first()
        val allAbsensi = dao.getAllAbsensi().first()
        val alertsGenerated = mutableListOf<String>()

        for (santri in santriList) {
            val santriAbsensi = allAbsensi.filter { it.santriId == santri.id }
            val total = santriAbsensi.size
            if (total > 0) {
                val hadir = santriAbsensi.count { it.status == "H" }
                val izin = santriAbsensi.count { it.status == "I" }
                val sakit = santriAbsensi.count { it.status == "S" }
                val alfa = santriAbsensi.count { it.status == "A" }
                val percent = (hadir.toDouble() / total.toDouble()) * 100.0

                if (percent < 75.0) {
                    val message = """
Assalamu'alaikum Ayah/Bunda.

Kami informasikan kehadiran ananda ${santri.namaLengkap} pada bulan $bulanNama sebesar ${String.format(Locale.US, "%.1f", percent)}%.

Rincian:
Hadir: $hadir sesi
Izin: $izin sesi
Sakit: $sakit sesi
Alfa: $alfa sesi

Mohon perhatian dan kerja sama Ayah/Bunda dalam meningkatkan kehadiran ananda dalam mengikuti kegiatan pembelajaran di Pondok Modern Al Aqsha.

Terima kasih.
                    """.trimIndent()

                    sendWhatsAppNotification(
                        recipient = santri.orangTuaNama.ifEmpty { "Wali Santri" },
                        phoneNumber = santri.orangTuaHp.ifEmpty { "+6281200000000" },
                        santriName = santri.namaLengkap,
                        messageType = "LOW_ATTENDANCE",
                        content = message
                    )
                    alertsGenerated.add("${santri.namaLengkap} (${String.format(Locale.US, "%.1f", percent)}%)")
                }
            }
        }
        return alertsGenerated
    }

    // --- Attendance Operations ---
    suspend fun saveAttendance(
        sesiId: String,
        attendanceList: List<Absensi>,
        photoUri: String?,
        actor: String
    ) {
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

        // Save absensi records
        dao.insertAbsensiList(attendanceList.map { it.copy(updatedAt = now, isLocked = true) })

        // Update session state
        val sesi = dao.getSesiById(sesiId)
        if (sesi != null) {
            dao.updateSesi(
                sesi.copy(
                    status = "COMPLETED",
                    photoUri = photoUri ?: sesi.photoUri,
                    photoCapturedAt = if (photoUri != null) now else sesi.photoCapturedAt
                )
            )
        }

        dao.insertAuditLog(
            AuditLog(
                actor = actor,
                action = "ATTENDANCE_SUBMIT",
                entityType = "SesiKbm",
                entityId = sesiId,
                detail = "Menyimpan absensi (${attendanceList.size} santri)",
                timestamp = now
            )
        )
    }

    // --- Izin Santri Workflow (Pengasuhan & OPPMA) ---
    suspend fun submitIzinSantri(
        santriId: String,
        jenis: String, // PULANG, IZIN, SAKIT, DISPEN
        subjenis: String,
        mulai: String,
        selesai: String,
        alasan: String,
        sumber: String, // PENGASUHAN, OPPMA
        actor: String
    ) {
        val izinId = "IZN-${UUID.randomUUID().toString().take(6).uppercase()}"
        val izin = IzinSantri(
            id = izinId,
            santriId = santriId,
            jenis = jenis,
            subjenis = subjenis,
            mulai = mulai,
            selesai = selesai,
            alasan = alasan,
            sumber = sumber,
            status = "APPROVED",
            approvedBy = actor
        )
        dao.insertIzinSantri(izin)

        // Automatically update impacted attendance sessions for today
        val today = InitialDataSeeder.getTodayDate()
        val santriObj = dao.getSantriById(santriId)
        if (santriObj != null) {
            val sessionsToday = dao.getSesiByTanggal(today).first().filter { it.kelasId == santriObj.kelasId }
            val mappedStatus = if (jenis == "SAKIT") "S" else "I"
            val reason = when (jenis) {
                "PULANG" -> "Izin Pulang Pengasuhan"
                "IZIN" -> "Izin Pengasuhan"
                "SAKIT" -> "Sakit OPPMA ($subjenis)"
                "DISPEN" -> "Dispen OPPMA ($subjenis)"
                else -> "Izin Sah"
            }

            for (sesi in sessionsToday) {
                dao.insertOrUpdateAbsensi(
                    Absensi(
                        sesiId = sesi.id,
                        santriId = santriId,
                        status = mappedStatus,
                        reasonCode = reason,
                        source = sumber,
                        recordedBy = actor,
                        isLocked = true
                    )
                )
            }
        }

        dao.insertAuditLog(
            AuditLog(
                actor = actor,
                action = "APPROVE_IZIN",
                entityType = "IzinSantri",
                entityId = izinId,
                detail = "Membuat izin $jenis santri $santriId ($alasan)",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )
    }

    // --- Guru Izin Workflow (6-Hour Rule & Emergency) ---
    suspend fun submitGuruIzin(
        guruId: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        alasan: String,
        hoursBeforeSession: Double,
        isEmergency: Boolean,
        actor: String
    ): Pair<Boolean, String> {
        // Business Rule RULE-09: Must be at least 6 hours before session, unless Emergency!
        if (hoursBeforeSession < 6.0 && !isEmergency) {
            return Pair(
                false,
                "Pengajuan izin reguler ditolak: waktu kurang dari 6 jam sebelum sesi dimulai ($hoursBeforeSession jam tersisa). Gunakan otorisasi Darurat / Emergency jika mendesak."
            )
        }

        val status = if (isEmergency) "EMERGENCY" else "APPROVED"
        val guruIzinId = "GIZ-${UUID.randomUUID().toString().take(6).uppercase()}"
        val guruIzin = GuruIzin(
            id = guruIzinId,
            guruId = guruId,
            tanggal = tanggal,
            jamMulai = jamMulai,
            jamSelesai = jamSelesai,
            alasan = alasan,
            isEmergency = isEmergency,
            status = status,
            approvedBy = if (isEmergency) "Otorisasi Darurat Admin" else "Disetujui Kepala Sekolah",
            hoursBeforeSession = hoursBeforeSession
        )
        dao.insertGuruIzin(guruIzin)

        // Find affected sessions and mark them as TEACHER_ABSENT
        val sessions = dao.getSesiByTanggal(tanggal).first().filter { it.guruId == guruId }
        for (sesi in sessions) {
            if (sesi.status != "COMPLETED") {
                dao.updateSesi(sesi.copy(status = "TEACHER_ABSENT"))
            }
        }

        dao.insertAuditLog(
            AuditLog(
                actor = actor,
                action = "GURU_IZIN",
                entityType = "GuruIzin",
                entityId = guruIzinId,
                detail = "Izin guru $guruId (${if (isEmergency) "Darurat" else "Reguler $hoursBeforeSession jam"}), ${sessions.size} sesi terdampak",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )

        return Pair(true, "Izin guru berhasil disimpan. Sesi terkait ditandai membutuhkan Guru Infal.")
    }

    // --- Assign Guru Infal (Substitute) ---
    suspend fun assignGuruInfal(
        sesiId: String,
        guruInfalId: String,
        actor: String
    ) {
        val sesi = dao.getSesiById(sesiId)
        if (sesi != null) {
            dao.updateSesi(
                sesi.copy(
                    guruInfalId = guruInfalId,
                    status = "SUBSTITUTE_ASSIGNED"
                )
            )

            dao.insertAuditLog(
                AuditLog(
                    actor = actor,
                    action = "ASSIGN_INFAL",
                    entityType = "SesiKbm",
                    entityId = sesiId,
                    detail = "Menetapkan Guru Infal $guruInfalId untuk sesi ${sesi.jamKode} (${sesi.kelasId})",
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                )
            )
        }
    }

    // --- Add Catatan / Nilai ---
    suspend fun addCatatan(catatan: CatatanSantri, actor: String) {
        dao.insertCatatan(catatan)
        dao.insertAuditLog(
            AuditLog(
                actor = actor,
                action = "CREATE_CATATAN",
                entityType = "CatatanSantri",
                entityId = catatan.id,
                detail = "${catatan.kategori}: ${catatan.judul}",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )
    }

    suspend fun insertNilai(nilai: Nilai) = dao.insertNilai(nilai)
    suspend fun updateNilai(nilai: Nilai) = dao.updateNilai(nilai)
    suspend fun deleteNilai(nilai: Nilai) = dao.deleteNilai(nilai)

    suspend fun saveNilai(nilai: Nilai, actor: String) {
        dao.insertNilai(nilai)
        dao.insertAuditLog(
            AuditLog(
                actor = actor,
                action = "SAVE_NILAI",
                entityType = "Nilai",
                entityId = nilai.id,
                detail = "Nilai ${nilai.jenis} skor ${nilai.score} untuk santri ${nilai.santriId}",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )
    }

    // --- Wali Santri Biodata Request ---
    suspend fun submitBiodataRequest(request: BiodataRequest) {
        dao.insertBiodataRequest(request)
        dao.insertAuditLog(
            AuditLog(
                actor = request.pemohon,
                action = "REQUEST_BIODATA",
                entityType = "BiodataRequest",
                entityId = request.id,
                detail = "Pengajuan ubah ${request.fieldName}: ${request.nilaiLama} -> ${request.nilaiBaru}",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )
    }

    suspend fun approveBiodataRequest(requestId: String, isApproved: Boolean, actor: String) {
        val requests = dao.getAllBiodataRequests().first()
        val target = requests.find { it.id == requestId } ?: return
        val newStatus = if (isApproved) "APPROVED" else "REJECTED"
        dao.updateBiodataRequest(target.copy(status = newStatus))

        if (isApproved) {
            val santri = dao.getSantriById(target.santriId)
            if (santri != null) {
                val updatedSantri = when (target.fieldName) {
                    "noHp", "orangTuaHp" -> santri.copy(orangTuaHp = target.nilaiBaru)
                    "alamat" -> santri.copy(alamat = target.nilaiBaru)
                    "rayon" -> santri.copy(rayon = target.nilaiBaru)
                    else -> santri
                }
                dao.updateSantri(updatedSantri)
            }
        }

        dao.insertAuditLog(
            AuditLog(
                actor = actor,
                action = "APPROVE_BIODATA",
                entityType = "BiodataRequest",
                entityId = requestId,
                detail = "Permintaan biodata status: $newStatus",
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
        )
    }

    companion object {
        fun getInstance(context: Context): AlAqshaRepository {
            return com.example.di.DatabaseModule.provideRepository(context)
        }
    }
}
