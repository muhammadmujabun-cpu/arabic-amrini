package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * User Entity - Sistem Autentikasi & Otorisasi RBAC Pondok Modern Al Aqsha
 */
@Entity(
    tableName = "user",
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["role"]),
        Index(value = ["referenceId"])
    ]
)
data class User(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val username: String,
    val passwordHash: String,
    val nama: String,
    val role: String, // ADMIN, GURU, PENGASUHAN, OPPMA, SATPAM, WALI_SANTRI
    val referenceId: String? = null, // ID relasi ke Guru (id), OrangTua (id), atau Satpam
    val email: String? = null,
    val noHp: String? = null,
    val isActive: Boolean = true,
    val lastLogin: String? = null,
    val createdAt: String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
)

/**
 * OrangTua Entity - Data Induk Orang Tua / Wali Santri
 */
@Entity(
    tableName = "orang_tua",
    indices = [
        Index(value = ["noHp"]),
        Index(value = ["userId"]),
        Index(value = ["nik"])
    ]
)
data class OrangTua(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String? = null, // Akun User login wali santri
    val namaLengkap: String,
    val hubungan: String = "AYAH", // AYAH, IBU, WALI
    val nik: String = "",
    val noHp: String, // Nomor WhatsApp aktif wali santri untuk notifikasi resmi pondok
    val email: String = "",
    val pekerjaan: String = "",
    val pendidikanTerakhir: String = "",
    val penghasilan: String = "",
    val alamat: String = "",
    val santriId: String? = null, // Relasi utama ke santri binaan
    val status: String = "ACTIVE" // ACTIVE, INACTIVE
)

/**
 * Santri Entity - Data Induk Santri Pondok Modern Al Aqsha
 */
@Entity(
    tableName = "santri",
    indices = [
        Index(value = ["nis"], unique = true),
        Index(value = ["kelasId"]),
        Index(value = ["orangTuaId"])
    ]
)
data class Santri(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nis: String,
    val nisn: String = "",
    val namaLengkap: String,
    val namaPanggilan: String = "",
    val jenisKelamin: String = "L", // "L" atau "P"
    val tempatLahir: String = "",
    val tanggalLahir: String = "",
    val kelasId: String,
    val orangTuaNama: String = "",
    val orangTuaHp: String = "",
    val rayon: String = "Asrama Al-Aqsha Utama",
    val alamat: String = "",
    val status: String = "ACTIVE", // ACTIVE, MUTASI, ALUMNI
    val orangTuaId: String? = null, // Relasi foreign key ke OrangTua.id
    val asrama: String = "Asrama Al-Aqsha Utama",
    val kamar: String = "",
    val fotoUrl: String? = null,
    // Biodata Detail Santri
    val waliKelas: String = "Ustadz Rahmat Hidayat, Lc.",
    val waliHujrah: String = "Ustadz Farhan",
    val pengasuhanBinaan: String = "Bagian Pengasuhan Santri Putra",
    val pengasuhan: String = "Bagian Pengasuhan Santri Putra",
    val jalan: String = "Jl. Pesantren No. 45",
    val jalanGang: String = "Jl. Pesantren No. 45",
    val dusun: String = "Dusun II",
    val rtRw: String = "RT 03 / RW 05",
    val desa: String = "Cibeusi",
    val kecamatan: String = "Jatinangor",
    val kabupaten: String = "Sumedang",
    val kabupatenKota: String = "Sumedang",
    val provinsi: String = "Jawa Barat",
    val kodePos: String = "45363",
    // Sekolah Asal
    val asalSekolahNama: String = "SMP Islam Terpadu Al Aqsha",
    val asalSekolahAlamat: String = "Jatinangor, Sumedang",
    val asalSekolahTahunLulus: String = "2023",
    val noIjazahAsal: String = "DN-01/D-SMP/23/00129",
    // Biodata Orang Tua
    val ayahNama: String = "Bapak Hendra Wijaya",
    val ayahStatus: String = "Hidup", // Hidup, Wafat, Cerai
    val ayahPekerjaan: String = "Wiraswasta",
    val ayahPenghasilan: String = "Rp 7.500.000 / bln",
    val ayahTelepon: String = "+6281298765432",
    val ibuNama: String = "Ibu Siti Aminah",
    val ibuStatus: String = "Hidup", // Hidup, Wafat, Cerai
    val ibuPekerjaan: String = "Guru",
    val ibuPenghasilan: String = "Rp 4.000.000 / bln",
    val ibuTelepon: String = "+6281298765433",
    val hubunganOrangTua: String = "Ayah Kandung",
    val pekerjaanOrangTua: String = "Wiraswasta",
    val pendidikanOrangTua: String = "S1",
    val alamatOrangTua: String = "Jl. Pesantren No. 45, Cibeusi"
)

/**
 * Guru Entity - Data Induk Pegawai & Asatidz Pondok Modern Al Aqsha
 */
@Entity(
    tableName = "guru",
    indices = [
        Index(value = ["nip"], unique = true),
        Index(value = ["userId"])
    ]
)
data class Guru(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nip: String,
    val nama: String,
    val noHp: String,
    val email: String,
    val mataPelajaranUtama: String,
    val status: String = "AKTIF", // AKTIF, CUTI
    val userId: String? = null, // Relasi ke User login asatidz
    val jenisKelamin: String = "L",
    val alamat: String = "",
    // Biodata Lengkap Pegawai
    val tempatLahir: String = "Bandung",
    val tanggalLahir: String = "1985-05-12",
    val fotoUrl: String? = null,
    val tahunMasuk: String = "2015",
    val statusPegawai: String = "GTY", // GTY, GTT, Abdi, Invite
    val tahunMutasi: String = "-",
    val jabatanUtama: String = "Guru", // Guru, TU, Pengasuhan, Wali Kelas, Pembina kamar, Kepala Unit, Anggota Unit, BK, Kesiswaan
    val jabatanLain: String = "Wali Kelas", // TU, Pengasuhan, Wali Kelas, Pembina kamar, Kepala Unit, bendahara Unit, BK, Kesiswaan
    val usernameAccount: String = "",
    val passwordAccount: String = ""
)

/**
 * Relation: Santri beserta Data Orang Tua
 */
data class SantriWithOrangTua(
    @Embedded val santri: Santri,
    @Relation(
        parentColumn = "orangTuaId",
        entityColumn = "id"
    )
    val orangTua: OrangTua?
)

/**
 * Relation: Orang Tua beserta Seluruh Santri Terkait
 */
data class OrangTuaWithSantri(
    @Embedded val orangTua: OrangTua,
    @Relation(
        parentColumn = "id",
        entityColumn = "orangTuaId"
    )
    val santriList: List<Santri>
)

/**
 * Relation: Guru beserta Akun Pengguna
 */
data class GuruWithUser(
    @Embedded val guru: Guru,
    @Relation(
        parentColumn = "userId",
        entityColumn = "id"
    )
    val user: User?
)

@Entity(tableName = "kelas")
data class Kelas(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nama: String, // "X-A", "XI-B", "XII-A"
    val tingkat: String, // "10", "11", "12"
    val waliKelasId: String,
    val waliKelasNama: String = "Ustadz Rahmat Hidayat, Lc.",
    val kapasitas: Int = 32
)

@Entity(tableName = "mata_pelajaran")
data class MataPelajaran(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val kode: String,
    val nama: String
)

@Entity(tableName = "jadwal")
data class Jadwal(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val hari: String, // "SABTU", "AHAD", "SENIN", "SELASA", "RABU", "KAMIS"
    val jamKode: String, // "T", "1", "2", "3", "4", "5", "6", "7", "8"
    val kelasId: String,
    val mapelId: String,
    val guruId: String,
    val active: Boolean = true
)

@Entity(
    tableName = "sesi_kbm",
    indices = [
        Index(value = ["tanggal", "jamKode", "kelasId"], unique = true)
    ]
)
data class SesiKbm(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val tanggal: String, // Format: YYYY-MM-DD
    val hari: String, // SABTU, AHAD, SENIN, SELASA, RABU, KAMIS, JUMAT
    val jamKode: String, // T (07.00-07.30), 1-8
    val waktuMulai: String,
    val waktuSelesai: String,
    val kelasId: String,
    val mapelId: String,
    val guruId: String,
    val guruInfalId: String? = null,
    val status: String = "SCHEDULED", // SCHEDULED, OPEN, COMPLETED, TEACHER_ABSENT, SUBSTITUTE_ASSIGNED, CANCELLED, HOLIDAY
    val photoUri: String? = null,
    val photoCapturedAt: String? = null
)

@Entity(
    tableName = "absensi",
    indices = [
        Index(value = ["sesiId", "santriId"], unique = true)
    ]
)
data class Absensi(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sesiId: String,
    val santriId: String,
    val status: String = "H", // H, I, S, A
    val reasonCode: String? = null,
    val source: String = "GURU", // GURU, PENGASUHAN, OPPMA, SYSTEM, ADMIN
    val recordedBy: String = "Ustadz Pengampu",
    val updatedAt: String = "",
    val isLocked: Boolean = false
)

@Entity(tableName = "izin_santri")
data class IzinSantri(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val santriId: String,
    val jenis: String, // PULANG, IZIN, SAKIT, DISPEN
    val subjenis: String? = null,
    val mulai: String, // YYYY-MM-DD
    val selesai: String, // YYYY-MM-DD
    val alasan: String,
    val sumber: String, // PENGASUHAN, OPPMA
    val status: String = "APPROVED", // PENDING, APPROVED, REJECTED
    val approvedBy: String = "Bagian Pengasuhan"
)

@Entity(tableName = "guru_izin")
data class GuruIzin(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val guruId: String,
    val tanggal: String,
    val jamMulai: String,
    val jamSelesai: String,
    val alasan: String,
    val isEmergency: Boolean = false,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED, EMERGENCY
    val approvedBy: String? = null,
    val hoursBeforeSession: Double = 8.0,
    val guruInfalId: String? = null
)

@Entity(tableName = "nilai")
data class Nilai(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val santriId: String,
    val mapelId: String,
    val jenis: String, // HARIAN, UTS, UAS, AKHIR_KELAS
    val periode: String, // e.g. "Ganjil 2026/2027"
    val score: Double,
    val catatan: String? = null
)

@Entity(tableName = "catatan_santri")
data class CatatanSantri(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val santriId: String,
    val kategori: String, // AKHLAK, PRESTASI, KEAKTIFAN, PELANGGARAN, PEMBINAAN
    val judul: String,
    val deskripsi: String,
    val tanggal: String,
    val dibuatOleh: String,
    val poin: Int = 0
)

@Entity(tableName = "biodata_request")
data class BiodataRequest(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val santriId: String,
    val pemohon: String,
    val fieldName: String,
    val nilaiLama: String,
    val nilaiBaru: String,
    val alasan: String,
    val tanggal: String,
    val status: String = "PENDING" // PENDING, APPROVED, REJECTED
)

@Entity(tableName = "audit_log")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actor: String,
    val action: String, // CREATE, UPDATE, DELETE, APPROVE, REJECT, ATTENDANCE_SUBMIT
    val entityType: String,
    val entityId: String,
    val detail: String,
    val timestamp: String
)

@Entity(tableName = "whatsapp_log")
data class WhatsAppLog(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val recipient: String,
    val phoneNumber: String,
    val santriName: String = "",
    val messageType: String, // LOW_ATTENDANCE, INFAL_ASSIGNMENT, PERIZINAN_APPROVED
    val content: String,
    val status: String = "SENT", // QUEUED, SENT, DELIVERED, FAILED
    val timestamp: String = "",
    val providerResponse: String = "HTTP 200 OK: message_id_mock_wa"
)

@Entity(tableName = "app_config")
data class AppConfig(
    @PrimaryKey val key: String,
    val value: String,
    val description: String = ""
)

/**
 * LedgerAkhlak Entity - Catatan Akhlak, Pelanggaran, dan Kepemimpinan dari Bagian Pengasuhan
 */
@Entity(
    tableName = "ledger_akhlak",
    indices = [
        Index(value = ["santriId"]),
        Index(value = ["semester"])
    ]
)
data class LedgerAkhlak(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val santriId: String,
    val semester: String = "Semester 1",
    val tahunAjaran: String = "2026/2027",
    val keaktifanJamaah: Int = 90, // Nilai 0 - 100
    val kepemimpinan: Int = 85, // Nilai 0 - 100
    val kecerdasan: Int = 88, // Nilai 0 - 100
    val kedisiplinan: Int = 92, // Nilai 0 - 100
    val daftarPelanggaran: String = "Nihil (Disiplin Terpuji)",
    val poinPelanggaran: Int = 0,
    val catatanPengasuhan: String = "Istiqomah sholat berjamaah di shaf awal, aktif dalam musyawarah hujrah."
)

/**
 * LedgerUnit Entity - Nilai dari Unit Khusus: Bahasa, Kitab Turats, & Tahfidz Al-Qur'an
 */
@Entity(
    tableName = "ledger_unit",
    indices = [
        Index(value = ["santriId"]),
        Index(value = ["semester"])
    ]
)
data class LedgerUnit(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val santriId: String,
    val semester: String = "Semester 1",
    val tahunAjaran: String = "2026/2027",
    // 1. Unit Bahasa (Language Development Center)
    val listeningScore: Double = 86.0,
    val readingScore: Double = 88.5,
    val translatingScore: Double = 82.0,
    val speakingScore: Double = 87.0,
    val writingScore: Double = 85.0,
    // 2. Unit Kitab Turats (Kajian Kitab Kuning)
    val kitabA: String = "Fathul Qorib: 85 (Jayyid Jiddan)",
    val kitabB: String = "Safinatun Najah: 90 (Mumtaz)",
    val kitabC: String = "Jurumiyah: 88 (Mumtaz)",
    // 3. Unit Tahfidz Al-Qur'an
    val tahfidzJuz: String = "Juz 30 (Juz 'Amma)",
    val tahfidzSurat: String = "An-Naba' s.d An-Nas",
    val tahfidzAyatKe: String = "Lengkap (Mutqin)",
    val tahfidzNilaiTes: Double = 93.5,
    val tahfidzPredikat: String = "Mumtaz"
)

