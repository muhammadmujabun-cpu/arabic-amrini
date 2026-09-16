package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AlAqshaDao
import com.example.data.local.InitialDataSeeder
import com.example.data.model.Absensi
import com.example.data.model.AuditLog
import com.example.data.model.Guru
import com.example.data.model.GuruIzin
import com.example.data.model.IzinSantri
import com.example.data.model.Santri
import com.example.di.DatabaseModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ApplicantType { SANTRI, STAFF }

data class PerizinanSummary(
    val totalIzinSantri: Int = 0,
    val activeIzinToday: Int = 0,
    val pendingIzinSantri: Int = 0,
    val totalGuruIzin: Int = 0,
    val pendingGuruIzin: Int = 0,
    val emergencyGuruIzin: Int = 0
)

/**
 * PerizinanViewModel - Manages Leave Requests (Izin Santri & Guru Izin)
 *
 * Direct DAO integration for responsive SQLite operations, state flows,
 * attendance synchronization, and audit trail logging.
 */
class PerizinanViewModel(
    application: Application,
    private val dao: AlAqshaDao = DatabaseModule.provideDao(application)
) : AndroidViewModel(application) {

    // --- UI Filters and Search State ---
    private val _selectedApplicantType = MutableStateFlow(ApplicantType.SANTRI)
    val selectedApplicantType: StateFlow<ApplicantType> = _selectedApplicantType.asStateFlow()

    private val _filterStatus = MutableStateFlow("ALL")
    val filterStatus: StateFlow<String> = _filterStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    )
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // --- Core Reactive Flows from Room DAO ---
    val allIzinSantri: StateFlow<List<IzinSantri>> = dao.getAllIzinSantri()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGuruIzin: StateFlow<List<GuruIzin>> = dao.getAllGuruIzin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSantri: StateFlow<List<Santri>> = dao.getAllSantri()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGuru: StateFlow<List<Guru>> = dao.getAllGuru()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeIzinToday: StateFlow<List<IzinSantri>> = dao.observeActiveIzinForDate(_selectedDate.value)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingIzinSantri: StateFlow<List<IzinSantri>> = dao.getIzinSantriByStatus("PENDING")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingGuruIzin: StateFlow<List<GuruIzin>> = dao.getGuruIzinByStatus("PENDING")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtered and Search Combined Flows ---
    val filteredIzinSantri: StateFlow<List<IzinSantri>> = combine(
        allIzinSantri,
        allSantri,
        _filterStatus,
        _searchQuery
    ) { izinList, santriList, status, query ->
        val santriMap = santriList.associateBy { it.id }
        izinList.filter { izin ->
            val matchesStatus = (status == "ALL") || izin.status.equals(status, ignoreCase = true)
            val santri = santriMap[izin.santriId]
            val matchesQuery = query.isBlank() ||
                    (santri?.namaLengkap?.contains(query, ignoreCase = true) == true) ||
                    (santri?.nis?.contains(query, ignoreCase = true) == true) ||
                    izin.alasan.contains(query, ignoreCase = true) ||
                    izin.jenis.contains(query, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredGuruIzin: StateFlow<List<GuruIzin>> = combine(
        allGuruIzin,
        allGuru,
        _filterStatus,
        _searchQuery
    ) { guruIzinList, guruList, status, query ->
        val guruMap = guruList.associateBy { it.id }
        guruIzinList.filter { izin ->
            val matchesStatus = when (status) {
                "ALL" -> true
                "EMERGENCY" -> izin.isEmergency || izin.status.equals("EMERGENCY", ignoreCase = true)
                else -> izin.status.equals(status, ignoreCase = true)
            }
            val guru = guruMap[izin.guruId]
            val matchesQuery = query.isBlank() ||
                    (guru?.nama?.contains(query, ignoreCase = true) == true) ||
                    izin.alasan.contains(query, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val perizinanSummary: StateFlow<PerizinanSummary> = combine(
        allIzinSantri,
        allGuruIzin,
        activeIzinToday
    ) { izinSantri, guruIzin, activeToday ->
        PerizinanSummary(
            totalIzinSantri = izinSantri.size,
            activeIzinToday = activeToday.size,
            pendingIzinSantri = izinSantri.count { it.status.equals("PENDING", ignoreCase = true) },
            totalGuruIzin = guruIzin.size,
            pendingGuruIzin = guruIzin.count { it.status.equals("PENDING", ignoreCase = true) },
            emergencyGuruIzin = guruIzin.count { it.isEmergency || it.status.equals("EMERGENCY", ignoreCase = true) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PerizinanSummary())

    // --- State Setters ---
    fun setApplicantType(type: ApplicantType) {
        _selectedApplicantType.value = type
    }

    fun setFilterStatus(status: String) {
        _filterStatus.value = status
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    // --- Santri Leave Operations ---

    /**
     * Submits a leave request for a student, writes to DAO, auto-locks attendance sessions for today,
     * and records an audit trail.
     */
    fun submitIzinSantri(
        santriId: String,
        jenis: String, // PULANG, IZIN, SAKIT, DISPEN
        subjenis: String,
        mulai: String,
        selesai: String,
        alasan: String,
        sumber: String, // PENGASUHAN, OPPMA
        actor: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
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

                // Sync attendance records for today if the student is currently enrolled
                val today = _selectedDate.value
                val santri = dao.getSantriById(santriId)
                if (santri != null) {
                    val sessionsToday = dao.getSesiByTanggal(today).first()
                        .filter { it.kelasId == santri.kelasId }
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

                // Audit log
                dao.insertAuditLog(
                    AuditLog(
                        actor = actor,
                        action = "SUBMIT_IZIN_SANTRI",
                        entityType = "IzinSantri",
                        entityId = izinId,
                        detail = "Izin $jenis ($subjenis) diajukan untuk santri $santriId s/d $selesai: $alasan",
                        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    )
                )

                _uiMessage.value = "Surat Izin Santri ($jenis) berhasil diproses & absensi disinkronkan."
            } catch (e: Exception) {
                _uiMessage.value = "Gagal memproses izin: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Updates an existing student leave request's approval status.
     */
    fun updateIzinSantriStatus(
        izinId: String,
        newStatus: String,
        approver: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getIzinSantriById(izinId)
            if (existing != null) {
                val updated = existing.copy(status = newStatus, approvedBy = approver)
                dao.updateIzinSantri(updated)

                dao.insertAuditLog(
                    AuditLog(
                        actor = approver,
                        action = "UPDATE_IZIN_STATUS",
                        entityType = "IzinSantri",
                        entityId = izinId,
                        detail = "Status perizinan santri diubah menjadi $newStatus oleh $approver",
                        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    )
                )
                _uiMessage.value = "Status izin diubah menjadi $newStatus."
            }
        }
    }

    /**
     * Deletes a student leave request.
     */
    fun deleteIzinSantri(izin: IzinSantri, actor: String = "Admin") {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteIzinSantri(izin)
            dao.insertAuditLog(
                AuditLog(
                    actor = actor,
                    action = "DELETE_IZIN_SANTRI",
                    entityType = "IzinSantri",
                    entityId = izin.id,
                    detail = "Menghapus izin santri ${izin.santriId} (${izin.jenis})",
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                )
            )
            _uiMessage.value = "Data izin santri berhasil dihapus."
        }
    }

    // --- Guru Leave Operations ---

    /**
     * Submits a teacher leave request with 6-hour policy validation, emergency override,
     * session status update, and audit logging.
     */
    fun submitGuruIzin(
        guruId: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        alasan: String,
        hoursBeforeSession: Double,
        isEmergency: Boolean,
        actor: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                // Business Rule RULE-09: Must be at least 6 hours before session, unless Emergency
                if (hoursBeforeSession < 6.0 && !isEmergency) {
                    _uiMessage.value = "Pengajuan ditolak: waktu kurang dari 6 jam sebelum sesi ($hoursBeforeSession jam). Gunakan opsi Darurat."
                    _isLoading.value = false
                    return@launch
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
                    approvedBy = if (isEmergency) "Otorisasi Darurat" else actor,
                    hoursBeforeSession = hoursBeforeSession
                )
                dao.insertGuruIzin(guruIzin)

                // Mark impacted sessions as TEACHER_ABSENT so a substitute (Guru Infal) can be assigned
                val sessions = dao.getSesiByTanggal(tanggal).first().filter { it.guruId == guruId }
                for (sesi in sessions) {
                    if (sesi.status != "COMPLETED") {
                        dao.updateSesi(sesi.copy(status = "TEACHER_ABSENT"))
                    }
                }

                dao.insertAuditLog(
                    AuditLog(
                        actor = actor,
                        action = "SUBMIT_GURU_IZIN",
                        entityType = "GuruIzin",
                        entityId = guruIzinId,
                        detail = "Izin guru $guruId (${if (isEmergency) "Darurat" else "Reguler $hoursBeforeSession jam"}), ${sessions.size} sesi terdampak",
                        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    )
                )

                _uiMessage.value = "Izin ustadz berhasil disimpan (${if (isEmergency) "Darurat" else "Disetujui"}). Sesi terdampak siap dijadwalkan Infal."
            } catch (e: Exception) {
                _uiMessage.value = "Gagal memproses izin guru: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Updates an existing teacher leave request's approval status.
     */
    fun updateGuruIzinStatus(
        guruIzinId: String,
        newStatus: String,
        approver: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getGuruIzinById(guruIzinId)
            if (existing != null) {
                val updated = existing.copy(status = newStatus, approvedBy = approver)
                dao.updateGuruIzin(updated)

                dao.insertAuditLog(
                    AuditLog(
                        actor = approver,
                        action = "UPDATE_GURU_IZIN_STATUS",
                        entityType = "GuruIzin",
                        entityId = guruIzinId,
                        detail = "Status izin guru diubah menjadi $newStatus oleh $approver",
                        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    )
                )
                _uiMessage.value = "Status izin guru diubah menjadi $newStatus."
            }
        }
    }

    /**
     * Deletes a teacher leave request.
     */
    fun deleteGuruIzin(guruIzin: GuruIzin, actor: String = "Admin") {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteGuruIzin(guruIzin)
            dao.insertAuditLog(
                AuditLog(
                    actor = actor,
                    action = "DELETE_GURU_IZIN",
                    entityType = "GuruIzin",
                    entityId = guruIzin.id,
                    detail = "Menghapus izin guru ${guruIzin.guruId} pada tanggal ${guruIzin.tanggal}",
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                )
            )
            _uiMessage.value = "Data izin guru berhasil dihapus."
        }
    }
}
