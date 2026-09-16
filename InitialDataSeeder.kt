package com.example.data.local

import com.example.data.model.Absensi
import com.example.data.model.AuditLog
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InitialDataSeeder {

    val KELAS_XA_ID = "KLS-XA"
    val KELAS_XIB_ID = "KLS-XIB"
    val KELAS_XIIA_ID = "KLS-XIIA"

    val GURU_RAHMAT_ID = "GRU-001"
    val GURU_DAHLAN_ID = "GRU-002"
    val GURU_LUQMAN_ID = "GRU-003"
    val GURU_ZULKIFLI_ID = "GRU-004"
    val GURU_FARHAN_INFAL_ID = "GRU-005"

    val MAPEL_TAHFIDZ_ID = "MP-TF"
    val MAPEL_ARAB_ID = "MP-BA"
    val MAPEL_FIQIH_ID = "MP-FQ"
    val MAPEL_HADITS_ID = "MP-HD"
    val MAPEL_MTK_ID = "MP-MT"

    fun getKelasList() = listOf(
        Kelas(id = KELAS_XA_ID, nama = "X-A", tingkat = "10", waliKelasId = GURU_RAHMAT_ID),
        Kelas(id = KELAS_XIB_ID, nama = "XI-B", tingkat = "11", waliKelasId = GURU_DAHLAN_ID),
        Kelas(id = KELAS_XIIA_ID, nama = "XII-A", tingkat = "12", waliKelasId = GURU_LUQMAN_ID)
    )

    fun getUserList() = listOf(
        User(
            id = "USR-ADMIN",
            username = "admin",
            passwordHash = "admin123",
            nama = "Administrator KMI Pondok Modern Al Aqsha",
            role = "ADMIN",
            email = "admin@alaqsha.sch.id",
            noHp = "+6281200000001"
        ),
        User(
            id = "USR-GURU-RAHMAT",
            username = "rahmat",
            passwordHash = "guru123",
            nama = "Ustadz Rahmat Hidayat, Lc.",
            role = "GURU",
            referenceId = GURU_RAHMAT_ID,
            email = "rahmat.hidayat@alaqsha.sch.id",
            noHp = "+6281234567801"
        ),
        User(
            id = "USR-GURU-DAHLAN",
            username = "dahlan",
            passwordHash = "guru123",
            nama = "Ustadz Ahmad Dahlan, M.Pd.",
            role = "GURU",
            referenceId = GURU_DAHLAN_ID,
            email = "ahmad.dahlan@alaqsha.sch.id",
            noHp = "+6281234567802"
        ),
        User(
            id = "USR-PENGASUHAN",
            username = "pengasuhan",
            passwordHash = "pengasuhan123",
            nama = "Ustadz Bagian Pengasuhan Santri",
            role = "PENGASUHAN",
            email = "pengasuhan@alaqsha.sch.id",
            noHp = "+6281200000002"
        ),
        User(
            id = "USR-OPPMA",
            username = "oppma",
            passwordHash = "oppma123",
            nama = "Pengurus OPPMA Bagian Keamanan & Kesehatan",
            role = "OPPMA",
            email = "oppma@alaqsha.sch.id",
            noHp = "+6281200000003"
        ),
        User(
            id = "USR-SATPAM",
            username = "satpam",
            passwordHash = "satpam123",
            nama = "Pak Joko (Satpam Gerbang Utama)",
            role = "SATPAM",
            noHp = "+6281200000004"
        ),
        User(
            id = "USR-WALI-010",
            username = "wali_ahmad",
            passwordHash = "wali123",
            nama = "Bapak Hendra Wijaya",
            role = "WALI_SANTRI",
            referenceId = "ORT-010",
            email = "hendra.wijaya@gmail.com",
            noHp = "+6281298765432"
        ),
        User(
            id = "USR-SAN-010",
            username = "santri_ahmad",
            passwordHash = "santri123",
            nama = "Muhammad Ahmad",
            role = "SANTRI",
            referenceId = "SAN-010",
            email = "ahmad.santri@alaqsha.sch.id",
            noHp = "+6281298765432"
        )
    )

    fun getOrangTuaList() = listOf(
        OrangTua(
            id = "ORT-010",
            userId = "USR-WALI-010",
            namaLengkap = "Bapak Hendra Wijaya",
            hubungan = "AYAH",
            nik = "3273011405780001",
            noHp = "+6281298765432",
            email = "hendra.wijaya@gmail.com",
            pekerjaan = "Wiraswasta",
            alamat = "Jl. Buah Batu No. 45, Bandung",
            santriId = "SAN-010",
            status = "ACTIVE"
        ),
        OrangTua(
            id = "ORT-001",
            namaLengkap = "H. Supriyadi",
            hubungan = "AYAH",
            nik = "3273011405780002",
            noHp = "+6281233344455",
            email = "supriyadi@gmail.com",
            pekerjaan = "PNS",
            alamat = "Jl. Raya Jatinangor No. 88",
            santriId = "SAN-001",
            status = "ACTIVE"
        ),
        OrangTua(
            id = "ORT-002",
            namaLengkap = "Bambang Irawan",
            hubungan = "AYAH",
            nik = "3273011405780003",
            noHp = "+6281277788899",
            alamat = "Tebet Timur Dalam, Jakarta Selatan",
            santriId = "SAN-002",
            status = "ACTIVE"
        ),
        OrangTua(
            id = "ORT-003",
            namaLengkap = "Drs. Mulyono",
            hubungan = "AYAH",
            nik = "3273011405780004",
            noHp = "+6281211122233",
            alamat = "Jl. Siliwangi No. 12, Cirebon",
            santriId = "SAN-003",
            status = "ACTIVE"
        ),
        OrangTua(
            id = "ORT-004",
            namaLengkap = "Ir. Farhan Iskandar",
            hubungan = "AYAH",
            nik = "3273011405780005",
            noHp = "+6281244455566",
            alamat = "Jl. Pajajaran No. 45, Bogor",
            santriId = "SAN-004",
            status = "ACTIVE"
        )
    )

    fun getGuruList() = listOf(
        Guru(
            id = GURU_RAHMAT_ID,
            nip = "198501122010011002",
            nama = "Ustadz Rahmat Hidayat, Lc.",
            noHp = "+6281234567801",
            email = "rahmat.hidayat@alaqsha.sch.id",
            mataPelajaranUtama = "Bahasa Arab & Nahwu",
            userId = "USR-GURU-RAHMAT"
        ),
        Guru(
            id = GURU_DAHLAN_ID,
            nip = "198205152008011004",
            nama = "Ustadz Ahmad Dahlan, M.Pd.",
            noHp = "+6281234567802",
            email = "ahmad.dahlan@alaqsha.sch.id",
            mataPelajaranUtama = "Fiqih & Ushul Fiqih",
            userId = "USR-GURU-DAHLAN"
        ),
        Guru(
            id = GURU_LUQMAN_ID,
            nip = "197803202005011001",
            nama = "Ustadz KH. Luqman Hakim, Al-Hafidz",
            noHp = "+6281234567803",
            email = "luqman.hakim@alaqsha.sch.id",
            mataPelajaranUtama = "Tahfidz Al-Qur'an"
        ),
        Guru(
            id = GURU_ZULKIFLI_ID,
            nip = "198811092014021003",
            nama = "Ustadz Zulkifli, S.Pd.I.",
            noHp = "+6281234567804",
            email = "zulkifli@alaqsha.sch.id",
            mataPelajaranUtama = "Hadits & Akhlak"
        ),
        Guru(
            id = GURU_FARHAN_INFAL_ID,
            nip = "199407222019031005",
            nama = "Ustadz Farhan Nugraha (Guru Infal)",
            noHp = "+6281234567805",
            email = "farhan.infal@alaqsha.sch.id",
            mataPelajaranUtama = "KMMI & Pengganti KBM"
        )
    )

    fun getMapelList() = listOf(
        MataPelajaran(id = MAPEL_TAHFIDZ_ID, kode = "TF-00", nama = "Tahfidz Al-Qur'an"),
        MataPelajaran(id = MAPEL_ARAB_ID, kode = "BA-01", nama = "Bahasa Arab"),
        MataPelajaran(id = MAPEL_FIQIH_ID, kode = "FQ-02", nama = "Fiqih"),
        MataPelajaran(id = MAPEL_HADITS_ID, kode = "HD-03", nama = "Hadits Nabawi"),
        MataPelajaran(id = MAPEL_MTK_ID, kode = "MT-04", nama = "Matematika")
    )

    fun getSantriList() = listOf(
        Santri(
            id = "SAN-010",
            nis = "20261010",
            nisn = "0082918271",
            namaLengkap = "Muhammad Ahmad",
            namaPanggilan = "Ahmad",
            jenisKelamin = "L",
            tempatLahir = "Bandung",
            tanggalLahir = "2009-05-14",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "Bapak Hendra Wijaya",
            orangTuaHp = "+6281298765432",
            rayon = "Asrama Umar bin Khattab No. 12",
            alamat = "Jl. Buah Batu No. 45, Bandung",
            status = "ACTIVE",
            orangTuaId = "ORT-010",
            asrama = "Asrama Umar bin Khattab",
            kamar = "Kamar 12"
        ),
        Santri(
            id = "SAN-001",
            nis = "20261001",
            nisn = "0082918260",
            namaLengkap = "Ahmad Fauzan",
            namaPanggilan = "Fauzan",
            jenisKelamin = "L",
            tempatLahir = "Sumedang",
            tanggalLahir = "2009-02-10",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "H. Supriyadi",
            orangTuaHp = "+6281233344455",
            rayon = "Asrama Abu Bakar No. 04",
            alamat = "Jl. Raya Jatinangor No. 88",
            status = "ACTIVE",
            orangTuaId = "ORT-001",
            asrama = "Asrama Abu Bakar",
            kamar = "Kamar 04"
        ),
        Santri(
            id = "SAN-002",
            nis = "20261002",
            nisn = "0082918261",
            namaLengkap = "Muhammad Ali",
            namaPanggilan = "Ali",
            jenisKelamin = "L",
            tempatLahir = "Jakarta",
            tanggalLahir = "2009-08-19",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "Bambang Irawan",
            orangTuaHp = "+6281277788899",
            rayon = "Asrama Ali bin Abi Thalib No. 08",
            alamat = "Tebet Timur Dalam, Jakarta Selatan",
            status = "ACTIVE",
            orangTuaId = "ORT-002",
            asrama = "Asrama Ali bin Abi Thalib",
            kamar = "Kamar 08"
        ),
        Santri(
            id = "SAN-003",
            nis = "20261003",
            nisn = "0082918262",
            namaLengkap = "Abdullah Umar",
            namaPanggilan = "Umar",
            jenisKelamin = "L",
            tempatLahir = "Cirebon",
            tanggalLahir = "2009-11-03",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "Drs. Mulyono",
            orangTuaHp = "+6281211122233",
            rayon = "Asrama Utsman bin Affan No. 02",
            alamat = "Jl. Siliwangi No. 12, Cirebon",
            status = "ACTIVE",
            orangTuaId = "ORT-003",
            asrama = "Asrama Utsman bin Affan",
            kamar = "Kamar 02"
        ),
        Santri(
            id = "SAN-004",
            nis = "20261004",
            nisn = "0082918263",
            namaLengkap = "Zaid bin Tsabit",
            namaPanggilan = "Zaid",
            jenisKelamin = "L",
            tempatLahir = "Bogor",
            tanggalLahir = "2009-01-28",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "Ir. Farhan Iskandar",
            orangTuaHp = "+6281244455566",
            rayon = "Asrama Bilal bin Rabah No. 06",
            alamat = "Jl. Pajajaran No. 21, Bogor",
            status = "ACTIVE",
            orangTuaId = "ORT-004",
            asrama = "Asrama Bilal bin Rabah",
            kamar = "Kamar 06"
        ),
        Santri(
            id = "SAN-005",
            nis = "20261005",
            nisn = "0082918264",
            namaLengkap = "Fatih Al-Ayyubi",
            namaPanggilan = "Fatih",
            jenisKelamin = "L",
            tempatLahir = "Surabaya",
            tanggalLahir = "2009-07-15",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "H. Syamsul Arifin",
            orangTuaHp = "+6281299900011",
            rayon = "Asrama Khalid bin Walid No. 09",
            alamat = "Jl. Kertajaya Indah No. 50, Surabaya",
            status = "ACTIVE"
        ),
        Santri(
            id = "SAN-006",
            nis = "20261006",
            nisn = "0082918265",
            namaLengkap = "Hamzah Al-Banjari",
            namaPanggilan = "Hamzah",
            jenisKelamin = "L",
            tempatLahir = "Banjarmasin",
            tanggalLahir = "2009-03-22",
            kelasId = KELAS_XA_ID,
            orangTuaNama = "H. Gusti Anshari",
            orangTuaHp = "+6281355566677",
            rayon = "Asrama Umar bin Khattab No. 15",
            alamat = "Jl. Lambung Mangkurat, Banjarmasin",
            status = "ACTIVE"
        )
    )

    fun getJadwalList() = listOf(
        Jadwal(hari = "SABTU", jamKode = "T", kelasId = KELAS_XA_ID, mapelId = MAPEL_TAHFIDZ_ID, guruId = GURU_LUQMAN_ID),
        Jadwal(hari = "SABTU", jamKode = "1", kelasId = KELAS_XA_ID, mapelId = MAPEL_ARAB_ID, guruId = GURU_RAHMAT_ID),
        Jadwal(hari = "SABTU", jamKode = "2", kelasId = KELAS_XA_ID, mapelId = MAPEL_FIQIH_ID, guruId = GURU_DAHLAN_ID),
        Jadwal(hari = "SABTU", jamKode = "3", kelasId = KELAS_XA_ID, mapelId = MAPEL_HADITS_ID, guruId = GURU_ZULKIFLI_ID),
        Jadwal(hari = "SABTU", jamKode = "4", kelasId = KELAS_XA_ID, mapelId = MAPEL_MTK_ID, guruId = GURU_RAHMAT_ID)
    )

    fun getTodayDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getSesiList(date: String): List<SesiKbm> = listOf(
        SesiKbm(
            id = "SESI-$date-T",
            tanggal = date,
            hari = "SABTU",
            jamKode = "T",
            waktuMulai = "07:00",
            waktuSelesai = "07:30",
            kelasId = KELAS_XA_ID,
            mapelId = MAPEL_TAHFIDZ_ID,
            guruId = GURU_LUQMAN_ID,
            status = "COMPLETED"
        ),
        SesiKbm(
            id = "SESI-$date-1",
            tanggal = date,
            hari = "SABTU",
            jamKode = "1",
            waktuMulai = "07:30",
            waktuSelesai = "08:10",
            kelasId = KELAS_XA_ID,
            mapelId = MAPEL_ARAB_ID,
            guruId = GURU_RAHMAT_ID,
            status = "OPEN"
        ),
        SesiKbm(
            id = "SESI-$date-2",
            tanggal = date,
            hari = "SABTU",
            jamKode = "2",
            waktuMulai = "08:10",
            waktuSelesai = "08:50",
            kelasId = KELAS_XA_ID,
            mapelId = MAPEL_FIQIH_ID,
            guruId = GURU_DAHLAN_ID,
            status = "SCHEDULED"
        ),
        SesiKbm(
            id = "SESI-$date-3",
            tanggal = date,
            hari = "SABTU",
            jamKode = "3",
            waktuMulai = "08:50",
            waktuSelesai = "09:30",
            kelasId = KELAS_XA_ID,
            mapelId = MAPEL_HADITS_ID,
            guruId = GURU_ZULKIFLI_ID,
            guruInfalId = GURU_FARHAN_INFAL_ID,
            status = "SUBSTITUTE_ASSIGNED"
        ),
        SesiKbm(
            id = "SESI-$date-4",
            tanggal = date,
            hari = "SABTU",
            jamKode = "4",
            waktuMulai = "09:30",
            waktuSelesai = "10:10",
            kelasId = KELAS_XA_ID,
            mapelId = MAPEL_MTK_ID,
            guruId = GURU_RAHMAT_ID,
            status = "SCHEDULED"
        )
    )

    fun getIzinSantriList(date: String) = listOf(
        IzinSantri(
            id = "IZN-001",
            santriId = "SAN-002", // Muhammad Ali
            jenis = "PULANG",
            subjenis = "Keperluan Keluarga / Pernikahan Saudara",
            mulai = date,
            selesai = date,
            alasan = "Menghadiri pernikahan kakak kandung di Jakarta",
            sumber = "PENGASUHAN",
            status = "APPROVED",
            approvedBy = "Ustadz H. Syarifudin (Pengasuhan)"
        ),
        IzinSantri(
            id = "IZN-002",
            santriId = "SAN-003", // Abdullah Umar
            jenis = "SAKIT",
            subjenis = "Rawat Inap Poskestren",
            mulai = date,
            selesai = date,
            alasan = "Demam tinggi & istirahat di klinik pondok",
            sumber = "OPPMA",
            status = "APPROVED",
            approvedBy = "OPPMA Bidang Kesehatan"
        ),
        IzinSantri(
            id = "IZN-003",
            santriId = "SAN-004", // Zaid bin Tsabit
            jenis = "DISPEN",
            subjenis = "Delegasi Lomba MQK Jawa Barat",
            mulai = date,
            selesai = date,
            alasan = "Mengikuti pembinaan & perlombaan Musabaqah Qira'atil Kutub",
            sumber = "OPPMA",
            status = "APPROVED",
            approvedBy = "OPPMA Bagian Pengajaran"
        )
    )

    fun getGuruIzinList(date: String) = listOf(
        GuruIzin(
            id = "GIZ-001",
            guruId = GURU_ZULKIFLI_ID,
            tanggal = date,
            jamMulai = "08:50",
            jamSelesai = "09:30",
            alasan = "Menghadiri Rapat Koordinasi Kemenag Wilayah",
            isEmergency = false,
            status = "APPROVED",
            approvedBy = "Kepala KMMI / Sekolah",
            hoursBeforeSession = 18.0
        )
    )

    fun getInitialAbsensi(sesiId: String, santriList: List<Santri>): List<Absensi> {
        return santriList.map { s ->
            when (s.id) {
                "SAN-002" -> Absensi(sesiId = sesiId, santriId = s.id, status = "I", reasonCode = "IZIN_PULANG", source = "PENGASUHAN", isLocked = true)
                "SAN-003" -> Absensi(sesiId = sesiId, santriId = s.id, status = "S", reasonCode = "SAKIT_OPPMA", source = "OPPMA", isLocked = true)
                "SAN-004" -> Absensi(sesiId = sesiId, santriId = s.id, status = "I", reasonCode = "DISPEN_OPPMA", source = "OPPMA", isLocked = true)
                "SAN-010" -> Absensi(sesiId = sesiId, santriId = s.id, status = "A", source = "GURU")
                else -> Absensi(sesiId = sesiId, santriId = s.id, status = "H", source = "GURU")
            }
        }
    }

    fun getNilaiList() = listOf(
        Nilai(santriId = "SAN-010", mapelId = MAPEL_ARAB_ID, jenis = "HARIAN", periode = "Ganjil 2026/2027", score = 88.0, catatan = "Kosa kata baik"),
        Nilai(santriId = "SAN-010", mapelId = MAPEL_FIQIH_ID, jenis = "UTS", periode = "Ganjil 2026/2027", score = 86.0, catatan = "Pemahaman bab sholat mantap"),
        Nilai(santriId = "SAN-010", mapelId = MAPEL_TAHFIDZ_ID, jenis = "HARIAN", periode = "Ganjil 2026/2027", score = 87.0, catatan = "Juz 2 mutqin"),
        Nilai(santriId = "SAN-001", mapelId = MAPEL_ARAB_ID, jenis = "HARIAN", periode = "Ganjil 2026/2027", score = 95.0, catatan = "Mumtaz"),
        Nilai(santriId = "SAN-001", mapelId = MAPEL_FIQIH_ID, jenis = "UTS", periode = "Ganjil 2026/2027", score = 94.0, catatan = "Mumtaz")
    )

    fun getCatatanList(date: String) = listOf(
        CatatanSantri(
            santriId = "SAN-010",
            kategori = "PEMBINAAN",
            judul = "Peringatan Absensi di Bawah 75%",
            deskripsi = "Kehadiran bulan berjalan 74.69% (H: 121, I: 16, S: 14, A: 11). Diperlukan motivasi dan komunikasi wali santri.",
            tanggal = date,
            dibuatOleh = "Wali Kelas X-A",
            poin = -5
        ),
        CatatanSantri(
            santriId = "SAN-010",
            kategori = "AKHLAK",
            judul = "Adab Sopan Santun Terpuji",
            deskripsi = "Menghormati asatidz dan gemar membantu kebersihan masjid.",
            tanggal = date,
            dibuatOleh = "Pengasuhan Santri",
            poin = 10
        ),
        CatatanSantri(
            santriId = "SAN-004",
            kategori = "PRESTASI",
            judul = "Juara 1 Lomba Kaligrafi Pesantren",
            deskripsi = "Menjuarai perlombaan kaligrafi tingkat rayon Jawa Barat.",
            tanggal = date,
            dibuatOleh = "Bagian Kesiswaan",
            poin = 25
        )
    )

    fun getAuditLogs(date: String) = listOf(
        AuditLog(actor = "Ustadz Rahmat Hidayat", action = "ATTENDANCE_SUBMIT", entityType = "SesiKbm", entityId = "SESI-$date-1", detail = "Menyimpan absensi sesi Jam 1 Bahasa Arab kelas X-A", timestamp = "$date 07:35"),
        AuditLog(actor = "Bagian Pengasuhan", action = "APPROVE", entityType = "IzinSantri", entityId = "IZN-001", detail = "Menyetujui izin pulang Muhammad Ali (SAN-002)", timestamp = "$date 06:45"),
        AuditLog(actor = "OPPMA Kesehatan", action = "CREATE", entityType = "IzinSantri", entityId = "IZN-002", detail = "Mencatat surat sakit santri Abdullah Umar di poskestren", timestamp = "$date 06:50"),
        AuditLog(actor = "Admin Akademik", action = "ASSIGN_INFAL", entityType = "GuruInfal", entityId = "SESI-$date-3", detail = "Menetapkan Ustadz Farhan sebagai Guru Infal menggantikan Ustadz Zulkifli", timestamp = "$date 06:55")
    )

    fun getLedgerAkhlakList() = listOf(
        LedgerAkhlak(
            id = "LAKH-010",
            santriId = "SAN-010",
            semester = "Semester 1",
            tahunAjaran = "2026/2027",
            keaktifanJamaah = 92,
            kepemimpinan = 88,
            kecerdasan = 89,
            kedisiplinan = 94,
            daftarPelanggaran = "Nihil (Disiplin Terpuji)",
            poinPelanggaran = 0,
            catatanPengasuhan = "Istiqomah di shaf pertama masjid, aktif dalam kegiatan pramuka & bahasa."
        ),
        LedgerAkhlak(
            id = "LAKH-001",
            santriId = "SAN-001",
            semester = "Semester 1",
            tahunAjaran = "2026/2027",
            keaktifanJamaah = 96,
            kepemimpinan = 95,
            kecerdasan = 94,
            kedisiplinan = 98,
            daftarPelanggaran = "Nihil (Ketua Hujrah Terpuji)",
            poinPelanggaran = 0,
            catatanPengasuhan = "Menjadi panutan bagi santri lainnya, amanah dalam memimpin kamar."
        ),
        LedgerAkhlak(
            id = "LAKH-002",
            santriId = "SAN-002",
            semester = "Semester 1",
            tahunAjaran = "2026/2027",
            keaktifanJamaah = 88,
            kepemimpinan = 84,
            kecerdasan = 86,
            kedisiplinan = 85,
            daftarPelanggaran = "Terlambat sholat Subuh 1x (sudah ta'zir adab)",
            poinPelanggaran = 5,
            catatanPengasuhan = "Semakin menunjukkan perbaikan adab dan kedisiplinan diri."
        )
    )

    fun getLedgerUnitList() = listOf(
        LedgerUnit(
            id = "LUNT-010",
            santriId = "SAN-010",
            semester = "Semester 1",
            tahunAjaran = "2026/2027",
            listeningScore = 88.0,
            readingScore = 90.0,
            translatingScore = 85.0,
            speakingScore = 89.0,
            writingScore = 86.5,
            kitabA = "Fathul Qorib: 86 (Jayyid Jiddan)",
            kitabB = "Safinatun Najah: 92 (Mumtaz)",
            kitabC = "Jurumiyah: 89 (Mumtaz)",
            tahfidzJuz = "Juz 30 (Juz 'Amma)",
            tahfidzSurat = "An-Naba s.d An-Nas",
            tahfidzAyatKe = "Lengkap (Mutqin)",
            tahfidzNilaiTes = 93.0,
            tahfidzPredikat = "Mumtaz"
        ),
        LedgerUnit(
            id = "LUNT-001",
            santriId = "SAN-001",
            semester = "Semester 1",
            tahunAjaran = "2026/2027",
            listeningScore = 95.0,
            readingScore = 96.0,
            translatingScore = 92.0,
            speakingScore = 94.0,
            writingScore = 93.0,
            kitabA = "Fathul Qorib: 94 (Mumtaz)",
            kitabB = "Safinatun Najah: 98 (Mumtaz)",
            kitabC = "Jurumiyah: 95 (Mumtaz)",
            tahfidzJuz = "Juz 1 & 2",
            tahfidzSurat = "Al-Baqarah",
            tahfidzAyatKe = "1 - 286",
            tahfidzNilaiTes = 97.0,
            tahfidzPredikat = "Mumtaz"
        )
    )
}
