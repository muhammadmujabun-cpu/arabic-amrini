# Kamus Data & Skema Database - Pondok Modern Al Aqsha

## 1. Ikhtisar Skema
Database lokal dirancang menggunakan Room (SQLite) dan kompatibel dengan PostgreSQL versi production.

---

## 2. Entitas & Tabel

### 1. `santri`
Menyimpan data identitas santri induk.
- `id` (VARCHAR, PK) - Contoh: `SAN-001`
- `nis` (VARCHAR, UNIQUE) - Nomor Induk Santri, contoh: `2024001`
- `nisn` (VARCHAR) - Nomor Induk Siswa Nasional
- `namaLengkap` (VARCHAR) - Nama lengkap santri
- `namaPanggilan` (VARCHAR) - Nama panggilan
- `jenisKelamin` (VARCHAR) - L / P
- `kelasId` (VARCHAR, FK -> kelas.id) - ID rombel aktif
- `asrama` (VARCHAR) - Kompleks asrama santri
- `kamar` (VARCHAR) - Nomor/nama kamar
- `namaWali` (VARCHAR) - Nama orang tua/wali
- `teleponWali` (VARCHAR) - Nomor WhatsApp aktif orang tua
- `alamatWali` (TEXT) - Domisili wali santri
- `statusSantri` (VARCHAR) - `AKTIF`, `MUTASI`, `ALUMNI`
- `fotoUrl` (VARCHAR) - Path foto avatar

### 2. `guru`
Data asatidz dan pengajar.
- `id` (VARCHAR, PK) - Contoh: `GRU-001`
- `nip` (VARCHAR, UNIQUE) - Nomor Induk Pegawai
- `nama` (VARCHAR) - Nama lengkap beserta gelar
- `mataPelajaranUtama` (VARCHAR) - Bidang studi utama
- `telepon` (VARCHAR) - Nomor kontak asatidz
- `status` (VARCHAR) - `AKTIF`, `CUTI`

### 3. `kelas` & `mata_pelajaran`
- `kelas`: `id` (PK), `nama` (e.g. `1-A KMI`), `tingkat` (1 s.d. 6), `waliKelasId` (FK), `tahunAjaran`
- `mata_pelajaran`: `id` (PK), `kode`, `nama`, `kategori` (`DINAS`, `PONDOK`, `BAHASA`)

### 4. `jadwal`
Jadwal KBM mingguan master.
- `id` (VARCHAR, PK)
- `hari` (VARCHAR) - `SABTU`, `AHAD`, `SENIN`, `SELASA`, `RABU`, `KAMIS` (Jumat dilarang)
- `jamKode` (VARCHAR) - `T` (Tahfidz), `1` s.d. `8`
- `kelasId` (VARCHAR, FK)
- `mapelId` (VARCHAR, FK)
- `guruId` (VARCHAR, FK)
- `ruangan` (VARCHAR)
- `active` (BOOLEAN)

### 5. `sesi_kbm`
Instansiasi sesi KBM harian.
- `id` (VARCHAR, PK) - Contoh: `SESI-2026-09-12-KLS-1A-1`
- `tanggal` (VARCHAR) - Format YYYY-MM-DD
- `hari` (VARCHAR)
- `jamKode` (VARCHAR)
- `waktuMulai` (VARCHAR) - e.g. `07:30`
- `waktuSelesai` (VARCHAR) - e.g. `08:10`
- `kelasId` (VARCHAR, FK)
- `mapelId` (VARCHAR, FK)
- `guruId` (VARCHAR, FK)
- `guruInfalId` (VARCHAR, FK, NULLABLE) - ID guru pengganti bila guru asli izin
- `materi` (TEXT)
- `status` (VARCHAR) - `SCHEDULED`, `TEACHER_PRESENT`, `TEACHER_ABSENT`, `COMPLETED`
- `guruCheckInTime` (VARCHAR, NULLABLE)

### 6. `absensi`
Catatan presensi santri per sesi jam pelajaran.
- `id` (VARCHAR, PK)
- `sesiId` (VARCHAR, FK -> sesi_kbm.id)
- `santriId` (VARCHAR, FK -> santri.id)
- `status` (VARCHAR) - `H` (Hadir), `S` (Sakit), `I` (Izin), `A` (Alfa)
- `keterangan` (TEXT)
- `disetujuiOleh` (VARCHAR) - Bagian Pengasuhan / OPPMA / Guru

### 7. `izin_santri`
Pencatatan izin santri multi-pintu (Pengasuhan & OPPMA) dan verifikasi pos satpam.
- `id` (VARCHAR, PK) - Contoh: `IZN-2026-001`
- `santriId` (VARCHAR, FK)
- `tipeIzin` (VARCHAR) - `PULANG`, `KELUAR_KOMPLEK`, `SAKIT_KLINIK`, `DISPENSASI_OPPMA`
- `kategori` (VARCHAR) - `PENGASUHAN`, `OPPMA`
- `tanggalMulai` (VARCHAR)
- `tanggalSelesai` (VARCHAR)
- `alasan` (TEXT)
- `status` (VARCHAR) - `DIAJUKAN`, `DISETUJUI`, `DITOLAK`, `KELUAR`, `KEMBALI`, `TERLAMBAT`
- `disetujuiOleh` (VARCHAR)
- `waktuKeluar` (VARCHAR) - Timestamp verifikasi gerbang pos satpam
- `waktuKembali` (VARCHAR) - Timestamp verifikasi kepulangan ke pondok
- `qrToken` (VARCHAR) - Token verifikasi QR Code terenkripsi

### 8. `guru_izin`
Pengajuan izin asatidz dengan validasi 6 jam.
- `id` (VARCHAR, PK)
- `guruId` (VARCHAR, FK)
- `tanggal` (VARCHAR)
- `jamMulai`, `jamSelesai` (VARCHAR)
- `alasan` (TEXT)
- `status` (VARCHAR) - `DIAJUKAN`, `DISETUJUI`, `DITOLAK`
- `hoursBeforeSession` (DOUBLE) - Selisih jam sebelum sesi pertama
- `isEmergency` (BOOLEAN) - Flag darurat/emergency bypass

### 9. `biodata_request`
Mekanisme pengajuan perubahan data oleh orang tua santri (RULE-16).
- `id` (VARCHAR, PK)
- `santriId` (VARCHAR, FK)
- `pemohon` (VARCHAR) - Nama wali pemohon
- `fieldName` (VARCHAR) - Nama field yang diajukan (e.g. `teleponWali`, `alamatWali`)
- `nilaiLama` (TEXT)
- `nilaiBaru` (TEXT)
- `alasan` (TEXT)
- `status` (VARCHAR) - `PENDING`, `APPROVED`, `REJECTED`
- `createdAt`, `updatedAt` (VARCHAR)

### 10. `whatsapp_log`
Catatan pengiriman pesan WhatsApp resmi pondok.
- `id` (VARCHAR, PK)
- `recipient` (VARCHAR)
- `phoneNumber` (VARCHAR)
- `santriName` (VARCHAR)
- `messageType` (VARCHAR) - e.g. `ALERT_LOW_ATTENDANCE`, `IZIN_NOTIFICATION`
- `content` (TEXT)
- `status` (VARCHAR) - `SENT`, `DELIVERED`, `FAILED`
- `timestamp` (VARCHAR)
- `providerResponse` (VARCHAR)

### 11. `audit_log`
Pencatatan riwayat aksi sistem (Audit Trail).
- `id` (VARCHAR, PK)
- `actor` (VARCHAR)
- `action` (VARCHAR)
- `detail` (TEXT)
- `timestamp` (VARCHAR)
- `ipAddress` (VARCHAR)
