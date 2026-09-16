# Sistem Manajemen Santri Pondok Modern Al Aqsha

**Sistem Informasi Terintegrasi Berbasis Sesi KBM, Presensi Otomatis, Perizinan Multi-Pintu, dan Portal Wali Santri**

---

## 1. Identitas Produk
- **Nama Aplikasi:** Manajemen Santri Pondok Modern Al Aqsha
- **Institusi:** Pondok Modern Al Aqsha
- **Target Pengguna:** Administrator Pusat, Guru Pengampu (Asatidz), Pengasuhan Santri, Organisasi Pelajar (OPPMA), Petugas Gerbang/Satpam, dan Wali Santri.
- **Arsitektur:** Clean MVVM Architecture, Single Source of Truth Repository, Room Local Persistence with Automatic KSP Engine, Reactive Jetpack Compose UI, dan REST API Server Architecture.

---

## 2. Prinsip Inti Sistem
1. **Satu Data Dimasukkan Satu Kali (Single Source of Truth):** Perizinan yang disetujui Pengasuhan atau OPPMA otomatis memutakhirkan status absensi santri di seluruh sesi KBM terkait, tanpa re-entry manual.
2. **Session-based Attendance (Bukan Daily-based):** Presensi dihitung per sesi jam pelajaran (Tahfidz 07.00–07.30, Jam 1–8) untuk mendeteksi bolos per jam dan mencegah kelas kosong tanpa guru pengampu.
3. **Strict Business Rules:**
   - **Hari Aktif:** Sabtu s.d. Kamis. Hari libur resmi pondok adalah **Jumat** (tidak ada KBM).
   - **Aturan 6 Jam Izin Guru:** Pengajuan izin guru harus dilakukan $\ge 6$ jam sebelum jam mengajar, kecuali jika diotorisasi Darurat/Emergency oleh Biro Akademik.
   - **Validasi Pagi Pukul 07.00:** Sebelum bel masuk berbunyi, sistem mendeteksi guru yang absen dan mewajibkan penetapan Guru Infal (pengganti).
   - **Ambang Batas Kehadiran 75%:** Santri dengan kehadiran $< 75\%$ otomatis ditandai status `PERLU_PERHATIAN` dan sistem mendispatch notifikasi WhatsApp resmi ke nomor wali santri.
   - **Privasi Data Wali Santri (RULE-16):** Wali santri hanya memiliki hak akses baca terhadap santri yang terikat dengan akun mereka, dan tidak dapat mengubah nilai atau absensi secara langsung (wajib melalui fitur *Parent Change Request* yang diverifikasi Admin).

---

## 3. Fitur & Modul Utama
- **Dashboard Eksekutif & Admin Pusat:** Metrik operasional harian, rekapitulasi 07.00 KBM, monitoring guru infal, persetujuan permohonan perubahan biodata wali santri, jejak audit operasional (Audit Trail), dan pengiriman notifikasi WhatsApp.
- **Sesi KBM & Presensi Guru:** Daftar sesi aktif harian, verifikasi kehadiran guru, filter santri izin/sakit otomatis, dan presensi santri cepat (Hadir/Sakit/Izin/Alfa).
- **Perizinan Multi-Pintu (Gate Verification):** Alur terpadu Pengasuhan & OPPMA (Izin, Sakit, Dispen), kartu izin digital dengan QR Code terenkripsi, verifikasi status santri keluar-masuk oleh satpam pos gerbang, dan tombol darurat penandaan santri terlambat/kembali.
- **Portal Wali Santri:** Tampilan privat capaian akademik, presensi multi-sesi, catatan pembinaan akhlak, prestasi santri, pelanggaran, serta formulir pengajuan perubahan biodata berotorisasi.

---

## 4. Struktur Direktori
```
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/          # Room DB, DAO, InitialDataSeeder
│   │   │   │   │   ├── model/          # Room Entities, Enums, UI State
│   │   │   │   │   └── repository/     # AlAqshaRepository, Business Logic
│   │   │   │   ├── ui/
│   │   │   │   │   ├── components/     # StatCard, StatusBadge, Dialogs
│   │   │   │   │   ├── screens/        # Admin, Guru, Perizinan, WaliSantri
│   │   │   │   │   ├── theme/          # Material 3 Color Schemes & Typography
│   │   │   │   │   └── AlAqshaViewModel.kt
│   │   │   │   └── MainActivity.kt
│   │   │   └── res/                    # Drawables, Strings, Mipmap assets
│   │   └── test/                       # Unit tests & Roborazzi screenshot tests
├── ARCHITECTURE.md                     # Dokumen arsitektur sistem
├── DATABASE.md                         # Skema database & kamus data
├── API.md                              # Dokumentasi REST API endpoints
├── SECURITY.md                         # Kebijakan otentikasi, otorisasi & audit
├── DEPLOYMENT.md                       # Panduan setup lokal & server production
├── BACKUP.md                           # Kebijakan backup, restore & disaster recovery
├── TESTING.md                          # Rencana pengujian & matriks AC
├── openapi.yaml                        # Spesifikasi OpenAPI 3.0
├── Dockerfile                          # Container Docker image production
└── docker-compose.yml                  # Multi-service stack (PostgreSQL + API + App)
```

---

## 5. Cara Menjalankan Aplikasi
### Lingkungan Android / Local Build
```bash
# Kompilasi dan verifikasi applet
gradle assembleDebug

# Menjalankan unit tests
gradle :app:testDebugUnitTest
```

---

## 6. Lisensi & Hak Cipta
Hak Cipta (c) 2026 Pondok Modern Al Aqsha. Seluruh hak cipta dilindungi undang-undang.
