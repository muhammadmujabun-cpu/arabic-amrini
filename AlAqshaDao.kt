package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.Absensi
import com.example.data.model.AppConfig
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
import com.example.data.model.WhatsAppLog
import kotlinx.coroutines.flow.Flow

@Dao
interface AlAqshaDao {

    // --- User (Autentikasi & RBAC) ---
    @Query("SELECT * FROM user ORDER BY nama ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): User?

    @Query("SELECT * FROM user WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM user WHERE role = :role ORDER BY nama ASC")
    fun getUsersByRole(role: String): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    // --- Santri ---
    @Query("SELECT * FROM santri ORDER BY namaLengkap ASC")
    fun getAllSantri(): Flow<List<Santri>>

    @Query("SELECT * FROM santri WHERE kelasId = :kelasId ORDER BY namaLengkap ASC")
    fun getSantriByKelas(kelasId: String): Flow<List<Santri>>

    @Query("SELECT * FROM santri WHERE orangTuaId = :orangTuaId ORDER BY namaLengkap ASC")
    fun getSantriByOrangTuaId(orangTuaId: String): Flow<List<Santri>>

    @Query("SELECT * FROM santri WHERE id = :id LIMIT 1")
    suspend fun getSantriById(id: String): Santri?

    @Query("SELECT * FROM santri WHERE id = :id LIMIT 1")
    fun observeSantriById(id: String): Flow<Santri?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSantri(santri: List<Santri>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSantriSingle(santri: Santri)

    @Update
    suspend fun updateSantri(santri: Santri)

    @Delete
    suspend fun deleteSantri(santri: Santri)

    // --- OrangTua (Wali Santri) ---
    @Query("SELECT * FROM orang_tua ORDER BY namaLengkap ASC")
    fun getAllOrangTua(): Flow<List<OrangTua>>

    @Query("SELECT * FROM orang_tua WHERE id = :id LIMIT 1")
    suspend fun getOrangTuaById(id: String): OrangTua?

    @Query("SELECT * FROM orang_tua WHERE userId = :userId LIMIT 1")
    suspend fun getOrangTuaByUserId(userId: String): OrangTua?

    @Query("SELECT * FROM orang_tua WHERE santriId = :santriId LIMIT 1")
    suspend fun getOrangTuaBySantriId(santriId: String): OrangTua?

    @Query("SELECT * FROM orang_tua WHERE santriId = :santriId LIMIT 1")
    fun observeOrangTuaBySantriId(santriId: String): Flow<OrangTua?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrangTua(orangTua: OrangTua)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrangTuaList(orangTuaList: List<OrangTua>)

    @Update
    suspend fun updateOrangTua(orangTua: OrangTua)

    // --- Guru ---
    @Query("SELECT * FROM guru ORDER BY nama ASC")
    fun getAllGuru(): Flow<List<Guru>>

    @Query("SELECT * FROM guru WHERE id = :id LIMIT 1")
    suspend fun getGuruById(id: String): Guru?

    @Query("SELECT * FROM guru WHERE userId = :userId LIMIT 1")
    suspend fun getGuruByUserId(userId: String): Guru?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuru(guruList: List<Guru>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuruSingle(guru: Guru)

    @Update
    suspend fun updateGuru(guru: Guru)

    @Delete
    suspend fun deleteGuru(guru: Guru)

    // --- Relasi Relasional (Room @Relation) ---
    @Transaction
    @Query("SELECT * FROM santri WHERE id = :santriId LIMIT 1")
    suspend fun getSantriWithOrangTua(santriId: String): SantriWithOrangTua?

    @Transaction
    @Query("SELECT * FROM orang_tua WHERE id = :orangTuaId LIMIT 1")
    suspend fun getOrangTuaWithSantri(orangTuaId: String): OrangTuaWithSantri?

    @Transaction
    @Query("SELECT * FROM guru WHERE id = :guruId LIMIT 1")
    suspend fun getGuruWithUser(guruId: String): GuruWithUser?

    // --- Kelas & Mapel ---
    @Query("SELECT * FROM kelas ORDER BY tingkat ASC, nama ASC")
    fun getAllKelas(): Flow<List<Kelas>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKelas(kelasList: List<Kelas>)

    @Query("SELECT * FROM mata_pelajaran ORDER BY nama ASC")
    fun getAllMapel(): Flow<List<MataPelajaran>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMapel(mapelList: List<MataPelajaran>)

    // --- Jadwal ---
    @Query("SELECT * FROM jadwal")
    fun getAllJadwal(): Flow<List<Jadwal>>

    @Query("SELECT * FROM jadwal WHERE active = 1")
    fun getActiveJadwal(): Flow<List<Jadwal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJadwal(jadwalList: List<Jadwal>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJadwalSingle(jadwal: Jadwal)

    @Update
    suspend fun updateJadwal(jadwal: Jadwal)

    @Delete
    suspend fun deleteJadwal(jadwal: Jadwal)

    // --- Sesi KBM ---
    @Query("SELECT * FROM sesi_kbm WHERE tanggal = :tanggal ORDER BY jamKode ASC")
    fun getSesiByTanggal(tanggal: String): Flow<List<SesiKbm>>

    @Query("SELECT * FROM sesi_kbm WHERE tanggal = :tanggal AND (guruId = :guruId OR guruInfalId = :guruId) ORDER BY jamKode ASC")
    fun getSesiByTanggalAndGuru(tanggal: String, guruId: String): Flow<List<SesiKbm>>

    @Query("SELECT * FROM sesi_kbm WHERE tanggal = :tanggal AND kelasId = :kelasId ORDER BY jamKode ASC")
    fun getSesiByTanggalAndKelas(tanggal: String, kelasId: String): Flow<List<SesiKbm>>

    @Query("SELECT * FROM sesi_kbm WHERE id = :sesiId LIMIT 1")
    suspend fun getSesiById(sesiId: String): SesiKbm?

    @Query("SELECT * FROM sesi_kbm WHERE id = :sesiId LIMIT 1")
    fun observeSesiById(sesiId: String): Flow<SesiKbm?>

    @Query("SELECT * FROM sesi_kbm ORDER BY tanggal DESC")
    fun getAllSesi(): Flow<List<SesiKbm>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSesi(sesiList: List<SesiKbm>)

    @Update
    suspend fun updateSesi(sesi: SesiKbm)

    // --- Absensi ---
    @Query("SELECT * FROM absensi WHERE sesiId = :sesiId")
    fun getAbsensiBySesi(sesiId: String): Flow<List<Absensi>>

    @Query("SELECT * FROM absensi WHERE santriId = :santriId")
    fun getAbsensiBySantri(santriId: String): Flow<List<Absensi>>

    @Query("SELECT * FROM absensi")
    fun getAllAbsensi(): Flow<List<Absensi>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAbsensiList(absensiList: List<Absensi>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAbsensi(absensi: Absensi)

    // --- Izin Santri ---
    @Query("SELECT * FROM izin_santri ORDER BY mulai DESC")
    fun getAllIzinSantri(): Flow<List<IzinSantri>>

    @Query("SELECT * FROM izin_santri WHERE santriId = :santriId ORDER BY mulai DESC")
    fun getIzinBySantri(santriId: String): Flow<List<IzinSantri>>

    @Query("SELECT * FROM izin_santri WHERE id = :id LIMIT 1")
    suspend fun getIzinSantriById(id: String): IzinSantri?

    @Query("SELECT * FROM izin_santri WHERE id = :id LIMIT 1")
    fun observeIzinSantriById(id: String): Flow<IzinSantri?>

    @Query("SELECT * FROM izin_santri WHERE status = :status ORDER BY mulai DESC")
    fun getIzinSantriByStatus(status: String): Flow<List<IzinSantri>>

    @Query("SELECT * FROM izin_santri WHERE status = 'APPROVED' AND :date >= mulai AND :date <= selesai")
    suspend fun getActiveIzinForDate(date: String): List<IzinSantri>

    @Query("SELECT * FROM izin_santri WHERE status = 'APPROVED' AND :date >= mulai AND :date <= selesai")
    fun observeActiveIzinForDate(date: String): Flow<List<IzinSantri>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIzinSantri(izin: IzinSantri)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIzinSantriList(izinList: List<IzinSantri>)

    @Update
    suspend fun updateIzinSantri(izin: IzinSantri)

    @Delete
    suspend fun deleteIzinSantri(izin: IzinSantri)

    // --- Guru Izin ---
    @Query("SELECT * FROM guru_izin ORDER BY tanggal DESC")
    fun getAllGuruIzin(): Flow<List<GuruIzin>>

    @Query("SELECT * FROM guru_izin WHERE id = :id LIMIT 1")
    suspend fun getGuruIzinById(id: String): GuruIzin?

    @Query("SELECT * FROM guru_izin WHERE id = :id LIMIT 1")
    fun observeGuruIzinById(id: String): Flow<GuruIzin?>

    @Query("SELECT * FROM guru_izin WHERE guruId = :guruId ORDER BY tanggal DESC")
    fun getGuruIzinByGuru(guruId: String): Flow<List<GuruIzin>>

    @Query("SELECT * FROM guru_izin WHERE status = :status ORDER BY tanggal DESC")
    fun getGuruIzinByStatus(status: String): Flow<List<GuruIzin>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuruIzin(guruIzin: GuruIzin)

    @Update
    suspend fun updateGuruIzin(guruIzin: GuruIzin)

    @Delete
    suspend fun deleteGuruIzin(guruIzin: GuruIzin)

    // --- Nilai ---
    @Query("SELECT * FROM nilai WHERE santriId = :santriId")
    fun getNilaiBySantri(santriId: String): Flow<List<Nilai>>

    @Query("SELECT * FROM nilai")
    fun getAllNilai(): Flow<List<Nilai>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNilai(nilai: Nilai)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNilaiList(nilaiList: List<Nilai>)

    @Update
    suspend fun updateNilai(nilai: Nilai)

    @Delete
    suspend fun deleteNilai(nilai: Nilai)

    // --- Ledger Akhlak ---
    @Query("SELECT * FROM ledger_akhlak ORDER BY semester DESC")
    fun getAllLedgerAkhlak(): Flow<List<LedgerAkhlak>>

    @Query("SELECT * FROM ledger_akhlak WHERE santriId = :santriId")
    fun getLedgerAkhlakBySantri(santriId: String): Flow<List<LedgerAkhlak>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerAkhlak(ledger: LedgerAkhlak)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerAkhlakList(ledgerList: List<LedgerAkhlak>)

    @Update
    suspend fun updateLedgerAkhlak(ledger: LedgerAkhlak)

    @Delete
    suspend fun deleteLedgerAkhlak(ledger: LedgerAkhlak)

    // --- Ledger Unit (Bahasa, Kitab Turats, Tahfidz) ---
    @Query("SELECT * FROM ledger_unit ORDER BY semester DESC")
    fun getAllLedgerUnit(): Flow<List<LedgerUnit>>

    @Query("SELECT * FROM ledger_unit WHERE santriId = :santriId")
    fun getLedgerUnitBySantri(santriId: String): Flow<List<LedgerUnit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerUnit(ledger: LedgerUnit)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerUnitList(ledgerList: List<LedgerUnit>)

    @Update
    suspend fun updateLedgerUnit(ledger: LedgerUnit)

    @Delete
    suspend fun deleteLedgerUnit(ledger: LedgerUnit)

    // --- Catatan Santri ---
    @Query("SELECT * FROM catatan_santri WHERE santriId = :santriId ORDER BY tanggal DESC")
    fun getCatatanBySantri(santriId: String): Flow<List<CatatanSantri>>

    @Query("SELECT * FROM catatan_santri ORDER BY tanggal DESC")
    fun getAllCatatan(): Flow<List<CatatanSantri>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatatan(catatan: CatatanSantri)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatatanList(catatanList: List<CatatanSantri>)

    // --- Biodata Request ---
    @Query("SELECT * FROM biodata_request ORDER BY tanggal DESC")
    fun getAllBiodataRequests(): Flow<List<BiodataRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBiodataRequest(request: BiodataRequest)

    @Update
    suspend fun updateBiodataRequest(request: BiodataRequest)

    // --- Audit Log ---
    @Query("SELECT * FROM audit_log ORDER BY id DESC LIMIT 100")
    fun getAuditLogs(): Flow<List<AuditLog>>

    @Insert
    suspend fun insertAuditLog(log: AuditLog)

    // --- WhatsApp Delivery Log ---
    @Query("SELECT * FROM whatsapp_log ORDER BY timestamp DESC")
    fun getAllWhatsAppLogs(): Flow<List<WhatsAppLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWhatsAppLog(log: WhatsAppLog)

    // --- App Config ---
    @Query("SELECT * FROM app_config")
    fun getAllConfigs(): Flow<List<AppConfig>>

    @Query("SELECT * FROM app_config WHERE `key` = :key LIMIT 1")
    suspend fun getConfigByKey(key: String): AppConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setConfig(config: AppConfig)
}
