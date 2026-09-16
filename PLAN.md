# PLAN: SISTEM MANAJEMEN SANTRI PONDOK MODERN AL AQSHA

## 1. Executive Summary & Architecture Overview
Sistem Manajemen Santri Pondok Modern Al Aqsha adalah sistem informasi terintegrasi operasional pondok pesantren modern (KBM, Absensi Berbasis Sesi, Perizinan Santri, Pelaporan Sakit/Dispen OPPMA, Perizinan Guru & Infal, Nilai Akademik, Pembinaan & Prestasi, dan Portal Wali Santri).

### Core Principles
1. **Single Source of Truth**: Satu data diinput satu kali (e.g., Izin dari Pengasuhan atau Sakit dari OPPMA langsung mengunci status KBM tanpa perlu input ulang guru).
2. **Session-Based Attendance**: Sesi KBM (Tahfidz + Jam 1 s.d. 8) adalah entitas poros absensi, bukan absensi harian lepas.
3. **Strict Business Rules**:
   - Hari aktif: Sabtu s.d. Kamis. Hari libur: Jumat (tidak menghasilkan sesi KBM reguler).
   - Tahfidz (07:00 - 07:30) + Jam 1-4 (07:30 - 10:10) + Jam 5-6 (10:50 - 12:10) + Jam 7-8 (13:40 - 15:00).
   - Istirahat Pagi (10:10 - 10:50) dan Ishoma (12:10 - 13:40) bukan sesi KBM.
   - Aturan izin guru: pengajuan minimal 6 jam sebelum sesi dimulai, kecuali alur Emergency.
   - Guru infal ditugaskan tanpa menghapus riwayat guru utama.
   - Deteksi otomatis kehadiran di bawah 75% memicu alert dan log WhatsApp.
   - Data scoping ketat: Wali Santri hanya dapat mengakses ananda mereka.

---

## 2. Technical Stack & Implementation Map
- **Runtime Environment**: Android Native (Kotlin + Jetpack Compose Material 3)
- **Local Persistence & Data Engine**: Room Database with SQLite, full relational entities, foreign keys, unique index constraints, and reactive Kotlin Coroutine `Flow`.
- **Architecture Pattern**: Clean Architecture + MVVM (Model-View-ViewModel) with dedicated Service layers in Repository:
  - `SessionEngineService` (Idempotent session generation, Friday holiday check)
  - `AttendanceService` (Photo capture, auto I/S reconciliation, Alfa fallback)
  - `LeaveService` (Pengasuhan leave to session mapping)
  - `HealthDispenService` (OPPMA sick & dispen mapping)
  - `TeacherLeaveService` (6-hour cutoff validation, substitute assignment)
  - `ReportNotificationService` (Attendance percentage, <75% WhatsApp alerts, 07:00 summary)
  - `AuditService` (Immutable audit logging for all critical mutations)
- **Design System**: Islamic Modern aesthetic (Al Aqsha Emerald Green `#006837`, Gold `#D4AF37`, Pure Canvas), meeting Material Design 3 guidelines.

---

## 3. Implementation Phases & Acceptance Criteria Checklist
- [x] **Phase 0 & 1: Foundation & Database Architecture**
  - Room Entities: `Santri`, `OrangTua`, `Guru`, `Kelas`, `MataPelajaran`, `Jadwal`, `SesiKbm`, `Absensi`, `IzinSantri`, `GuruIzin`, `Nilai`, `CatatanSantri`, `BiodataRequest`, `AuditLog`, `WhatsAppLog`, `AppConfig`.
- [x] **Phase 2: Attendance Core & Session Generator Engine**
  - Generator KBM: Tahfidz + 8 Sesi. Jumat = Libur.
  - Kamera bukti kehadiran per sesi.
- [x] **Phase 3: Cross-Portal Permissions & Automated Mapping**
  - Pengasuhan Izin -> Status I otomatis.
  - OPPMA Sakit/Dispen -> Status S/I otomatis.
  - Aturan Guru Izin 6 Jam & Penugasan Guru Infal.
- [x] **Phase 4: Academic & Grades**
  - Nilai Harian, UTS, UAS, Ujian Akhir Kelas.
- [x] **Phase 5: Student Care, Conduct & Records**
  - Pengasuhan (Akhlak, Sholat Jamaah, Kajian) & Kesiswaan (Prestasi, Pelanggaran, Pembinaan).
- [x] **Phase 6: Scoped Parent Portal (Wali Santri)**
  - Tampilan ananda, perizinan, mutasi biodata (Parent Change Request).
- [x] **Phase 7: Automation, <75% Low Attendance Alert & WhatsApp Log**
- [x] **Phase 8: Audit Trail, Security Scoping & Documentation**
