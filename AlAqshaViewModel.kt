package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Absensi
import com.example.data.model.AuditLog
import com.example.data.model.BiodataRequest
import com.example.data.model.CatatanSantri
import com.example.data.model.Guru
import com.example.data.model.GuruIzin
import com.example.data.model.IzinSantri
import com.example.data.model.Jadwal
import com.example.data.model.Kelas
import com.example.data.model.LedgerAkhlak
import com.example.data.model.LedgerUnit
import com.example.data.model.MataPelajaran
import com.example.data.model.Nilai
import com.example.data.model.OrangTua
import com.example.data.model.Santri
import com.example.data.model.SesiKbm
import com.example.data.model.User
import com.example.data.repository.AlAqshaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppRole(val title: String, val subtitle: String) {
    ADMIN("Portal Admin", "Kontrol Sistem & Master Data"),
    GURU("Portal Guru", "Absensi KBM & Nilai Siswa"),
    WALI_KELAS("Portal Wali Kelas", "Monitoring Kelas & Santri"),
    PENGASUHAN("Portal Pengasuhan", "Izin Santri, Sholat & Akhlak"),
    OPPMA("Portal OPPMA", "Sakit & Dispensasi Kegiatan"),
    KESISWAAN("Portal Kesiswaan", "Prestasi & Catatan Santri"),
    WALI_SANTRI("Portal Wali Santri", "Informasi Ananda & Laporan WA"),
    PIMPINAN("Portal Pimpinan", "Monitoring & Otorisasi KBM")
}

data class AttendanceSummary(
    val totalSesi: Int,
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alfa: Int,
    val percentage: Double
)

class AlAqshaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = com.example.di.DatabaseModule.provideRepository(application)

    // Current authenticated user
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Current selected portal/role
    private val _currentRole = MutableStateFlow(AppRole.GURU)
    val currentRole: StateFlow<AppRole> = _currentRole.asStateFlow()

    // Current selected date
    private val _selectedDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    )
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Active session for Guru attendance screen
    private val _activeSesiId = MutableStateFlow<String?>("SESI-${_selectedDate.value}-1")
    val activeSesiId: StateFlow<String?> = _activeSesiId.asStateFlow()

    // Active santri for Wali Santri view (default to Muhammad Ahmad SAN-010)
    private val _activeSantriId = MutableStateFlow("SAN-010")
    val activeSantriId: StateFlow<String> = _activeSantriId.asStateFlow()

    // UI Feedback Messages (Snackbar / Toast alert)
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    // Repository Flows
    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrangTua: StateFlow<List<OrangTua>> = repository.allOrangTua
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSantri: StateFlow<List<Santri>> = repository.allSantri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGuru: StateFlow<List<Guru>> = repository.allGuru
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allKelas: StateFlow<List<Kelas>> = repository.allKelas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMapel: StateFlow<List<MataPelajaran>> = repository.allMapel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGuruIzin: StateFlow<List<GuruIzin>> = repository.allGuruIzin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allIzinSantri: StateFlow<List<IzinSantri>> = repository.allIzinSantri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAuditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBiodataRequests: StateFlow<List<BiodataRequest>> = repository.allBiodataRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWhatsAppLogs: StateFlow<List<com.example.data.model.WhatsAppLog>> = repository.allWhatsAppLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allConfigs: StateFlow<List<com.example.data.model.AppConfig>> = repository.allConfigs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJadwal: StateFlow<List<Jadwal>> = repository.allJadwal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNilai: StateFlow<List<Nilai>> = repository.allNilai
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLedgerAkhlak: StateFlow<List<LedgerAkhlak>> = repository.allLedgerAkhlak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLedgerUnit: StateFlow<List<LedgerUnit>> = repository.allLedgerUnit
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sesiToday: StateFlow<List<SesiKbm>> = repository.getSesiByTanggal(_selectedDate.value)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Authentication Logic
    fun login(username: String, password: String, onSuccess: (User) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username.trim())
            if (user == null) {
                onError("Username tidak ditemukan!")
                return@launch
            }
            if (user.passwordHash != password.trim()) {
                onError("Password tidak sesuai!")
                return@launch
            }
            _currentUser.value = user
            val mappedRole = when (user.role.uppercase()) {
                "ADMIN" -> AppRole.ADMIN
                "GURU" -> AppRole.GURU
                "WALI_KELAS" -> AppRole.WALI_KELAS
                "PENGASUHAN" -> AppRole.PENGASUHAN
                "OPPMA" -> AppRole.OPPMA
                "KESISWAAN" -> AppRole.KESISWAAN
                "WALI_SANTRI" -> AppRole.WALI_SANTRI
                "PIMPINAN" -> AppRole.PIMPINAN
                "SANTRI" -> AppRole.WALI_SANTRI
                else -> AppRole.GURU
            }
            _currentRole.value = mappedRole
            _uiMessage.value = "Selamat datang, ${user.nama}!"
            onSuccess(user)
        }
    }

    fun registerSantri(nama: String, username: String, email: String, password: String, onSuccess: (User) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || password.isBlank() || nama.isBlank()) {
                onError("Kolom Nama, Username, dan Password wajib diisi!")
                return@launch
            }
            val existing = repository.getUserByUsername(username.trim())
            if (existing != null) {
                onError("Username '$username' sudah terdaftar. Silakan pilih username lain.")
                return@launch
            }
            val newUser = User(
                username = username.trim(),
                passwordHash = password.trim(),
                nama = nama.trim(),
                role = "SANTRI",
                email = email.trim().ifEmpty { null }
            )
            repository.insertUser(newUser)
            _currentUser.value = newUser
            _currentRole.value = AppRole.WALI_SANTRI
            _uiMessage.value = "Pendaftaran Santri berhasil! Selamat datang di Al Aqsha Digital."
            onSuccess(newUser)
        }
    }

    fun logout() {
        _currentUser.value = null
        _uiMessage.value = "Anda telah berhasil keluar dari akun."
    }

    fun setRole(role: AppRole) {
        _currentRole.value = role
    }

    fun setActiveSesi(sesiId: String) {
        _activeSesiId.value = sesiId
    }

    fun setActiveSantri(santriId: String) {
        _activeSantriId.value = santriId
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    fun showMessage(msg: String) {
        _uiMessage.value = msg
    }

    // Attendance Submission
    fun submitAttendance(
        sesiId: String,
        attendanceList: List<Absensi>,
        photoUri: String?,
        actor: String
    ) {
        viewModelScope.launch {
            repository.saveAttendance(sesiId, attendanceList, photoUri, actor)
            _uiMessage.value = "Absensi sesi berhasil disimpan ke sistem dengan bukti foto!"
        }
    }

    // Submit Izin Santri (Pengasuhan / OPPMA)
    fun submitIzinSantri(
        santriId: String,
        jenis: String,
        subjenis: String,
        mulai: String,
        selesai: String,
        alasan: String,
        sumber: String,
        actor: String
    ) {
        viewModelScope.launch {
            repository.submitIzinSantri(santriId, jenis, subjenis, mulai, selesai, alasan, sumber, actor)
            _uiMessage.value = "Surat izin/sakit santri berhasil disahkan dan disinkronkan ke sesi KBM."
        }
    }

    // Submit Guru Izin with 6-hour validation rule
    fun submitGuruIzin(
        guruId: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        alasan: String,
        hoursBeforeSession: Double,
        isEmergency: Boolean,
        actor: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val (success, message) = repository.submitGuruIzin(
                guruId, tanggal, jamMulai, jamSelesai, alasan, hoursBeforeSession, isEmergency, actor
            )
            _uiMessage.value = message
            onResult(success, message)
        }
    }

    // Assign Guru Infal
    fun assignGuruInfal(sesiId: String, guruInfalId: String, actor: String) {
        viewModelScope.launch {
            repository.assignGuruInfal(sesiId, guruInfalId, actor)
            _uiMessage.value = "Guru Infal pengganti berhasil ditugaskan untuk sesi tersebut."
        }
    }

    // Add Catatan Santri (Akhlak, Prestasi, Pelanggaran, Pembinaan)
    fun addCatatan(catatan: CatatanSantri, actor: String) {
        viewModelScope.launch {
            repository.addCatatan(catatan, actor)
            _uiMessage.value = "Catatan santri (${catatan.kategori}) berhasil disimpan."
        }
    }

    // Save Nilai
    fun saveNilai(nilai: Nilai, actor: String) {
        viewModelScope.launch {
            repository.saveNilai(nilai, actor)
            _uiMessage.value = "Nilai berhasil disimpan ke dalam buku nilai akademik."
        }
    }

    // Request Biodata Update by Wali Santri
    fun submitBiodataRequest(request: BiodataRequest) {
        viewModelScope.launch {
            repository.submitBiodataRequest(request)
            _uiMessage.value = "Permohonan update biodata telah dikirim ke Admin untuk verifikasi."
        }
    }

    fun approveBiodataRequest(requestId: String, isApproved: Boolean, actor: String) {
        viewModelScope.launch {
            repository.approveBiodataRequest(requestId, isApproved, actor)
            _uiMessage.value = if (isApproved) "Permohonan perubahan biodata disetujui." else "Permohonan ditolak."
        }
    }

    // Generator Sesi KBM (AC-001, AC-002, AC-004, AC-023)
    fun generateDailySessions(tanggal: String, hari: String) {
        viewModelScope.launch {
            val (count, message) = repository.generateSessionsForDate(tanggal, hari)
            _uiMessage.value = message
        }
    }

    // Scanner Kehadiran <75% & WhatsApp Dispatcher (AC-017, AC-018)
    fun runLowAttendanceScan(bulan: String = "September 2026") {
        viewModelScope.launch {
            val alerts = repository.runLowAttendanceScan(bulan)
            if (alerts.isEmpty()) {
                _uiMessage.value = "Semua santri memiliki kehadiran >= 75%. Tidak ada notifikasi WhatsApp yang dikirim."
            } else {
                _uiMessage.value = "Berhasil mendeteksi ${alerts.size} santri < 75% dan mengirim notifikasi WhatsApp resmi ke wali santri."
            }
        }
    }

    // Kirim notifikasi WhatsApp manual/test
    fun sendWhatsAppMessage(
        recipient: String,
        phoneNumber: String,
        santriName: String,
        messageType: String,
        content: String
    ) {
        viewModelScope.launch {
            repository.sendWhatsAppNotification(recipient, phoneNumber, santriName, messageType, content)
            _uiMessage.value = "Pesan WhatsApp resmi berhasil dikirim ke $phoneNumber ($recipient)."
        }
    }

    // Flow for specific Sesi attendance
    fun getAbsensiForSesi(sesiId: String) = repository.getAbsensiBySesi(sesiId)

    // Flow for specific Santri details
    fun getAbsensiForSantri(santriId: String) = repository.getAbsensiBySantri(santriId)
    fun getNilaiForSantri(santriId: String) = repository.getNilaiBySantri(santriId)
    fun getCatatanForSantri(santriId: String) = repository.getCatatanBySantri(santriId)
    fun getLedgerAkhlakForSantri(santriId: String) = repository.getLedgerAkhlakBySantri(santriId)
    fun getLedgerUnitForSantri(santriId: String) = repository.getLedgerUnitBySantri(santriId)

    // --- Admin Operations ---
    fun savePegawai(guru: Guru, username: String? = null, password: String? = null) {
        viewModelScope.launch {
            repository.saveGuru(guru)
            if (!username.isNullOrBlank() && !password.isNullOrBlank()) {
                val role = when (guru.jabatanUtama.uppercase()) {
                    "WALI KELAS" -> "WALI_KELAS"
                    "PENGASUHAN" -> "PENGASUHAN"
                    "OPPMA" -> "OPPMA"
                    "KESISWAAN" -> "KESISWAAN"
                    "BK" -> "GURU"
                    "TU" -> "ADMIN"
                    else -> "GURU"
                }
                val existingUser = repository.getUserByUsername(username.trim())
                if (existingUser != null) {
                    repository.insertUser(existingUser.copy(passwordHash = password.trim(), nama = guru.nama, role = role, referenceId = guru.id))
                } else {
                    repository.insertUser(
                        User(
                            id = guru.userId ?: "USR-GURU-${guru.id}",
                            username = username.trim(),
                            passwordHash = password.trim(),
                            nama = guru.nama,
                            role = role,
                            referenceId = guru.id,
                            email = guru.email,
                            noHp = guru.noHp
                        )
                    )
                }
            }
            _uiMessage.value = "Data Pegawai '${guru.nama}' berhasil disimpan."
        }
    }

    fun deletePegawai(guru: Guru) {
        viewModelScope.launch {
            repository.deleteGuru(guru)
            _uiMessage.value = "Data Pegawai '${guru.nama}' berhasil dihapus."
        }
    }

    fun saveSantri(santri: Santri) {
        viewModelScope.launch {
            repository.saveSantri(santri)
            _uiMessage.value = "Data Santri '${santri.namaLengkap}' berhasil disimpan."
        }
    }

    fun deleteSantri(santri: Santri) {
        viewModelScope.launch {
            repository.deleteSantri(santri)
            _uiMessage.value = "Data Santri '${santri.namaLengkap}' berhasil dihapus."
        }
    }

    fun saveJadwal(jadwal: Jadwal) {
        viewModelScope.launch {
            repository.saveJadwal(jadwal)
            _uiMessage.value = "Jadwal KBM berhasil disimpan."
        }
    }

    fun deleteJadwal(jadwal: Jadwal) {
        viewModelScope.launch {
            repository.deleteJadwal(jadwal)
            _uiMessage.value = "Jadwal KBM berhasil dihapus."
        }
    }

    fun saveNilai(nilai: Nilai) {
        viewModelScope.launch {
            repository.insertNilai(nilai)
            _uiMessage.value = "Nilai santri berhasil disimpan."
        }
    }

    fun updateNilai(nilai: Nilai) {
        viewModelScope.launch {
            repository.updateNilai(nilai)
            _uiMessage.value = "Nilai santri berhasil diperbarui."
        }
    }

    fun deleteNilai(nilai: Nilai) {
        viewModelScope.launch {
            repository.deleteNilai(nilai)
            _uiMessage.value = "Nilai santri berhasil dihapus."
        }
    }

    fun saveLedgerAkhlak(ledger: LedgerAkhlak) {
        viewModelScope.launch {
            repository.saveLedgerAkhlak(ledger)
            _uiMessage.value = "Ledger Akhlak berhasil disimpan."
        }
    }

    fun updateLedgerAkhlak(ledger: LedgerAkhlak) {
        viewModelScope.launch {
            repository.updateLedgerAkhlak(ledger)
            _uiMessage.value = "Ledger Akhlak berhasil diperbarui."
        }
    }

    fun deleteLedgerAkhlak(ledger: LedgerAkhlak) {
        viewModelScope.launch {
            repository.deleteLedgerAkhlak(ledger)
            _uiMessage.value = "Ledger Akhlak berhasil dihapus."
        }
    }

    fun saveLedgerUnit(ledger: LedgerUnit) {
        viewModelScope.launch {
            repository.saveLedgerUnit(ledger)
            _uiMessage.value = "Ledger Unit berhasil disimpan."
        }
    }

    fun updateLedgerUnit(ledger: LedgerUnit) {
        viewModelScope.launch {
            repository.updateLedgerUnit(ledger)
            _uiMessage.value = "Ledger Unit berhasil diperbarui."
        }
    }

    fun deleteLedgerUnit(ledger: LedgerUnit) {
        viewModelScope.launch {
            repository.deleteLedgerUnit(ledger)
            _uiMessage.value = "Ledger Unit berhasil dihapus."
        }
    }

    fun createManualUser(nama: String, username: String, password: String, role: String, refId: String? = null) {
        viewModelScope.launch {
            val existing = repository.getUserByUsername(username.trim())
            if (existing != null) {
                _uiMessage.value = "Username '$username' sudah ada!"
                return@launch
            }
            val newUser = User(
                username = username.trim(),
                passwordHash = password.trim(),
                nama = nama.trim(),
                role = role.trim().uppercase(),
                referenceId = refId?.trim()
            )
            repository.insertUser(newUser)
            _uiMessage.value = "Akun manual untuk $nama ($role) berhasil dibuat!"
        }
    }
}
