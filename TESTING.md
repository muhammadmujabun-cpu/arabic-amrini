# Dokumen Pengujian & Matriks Kriteria Penerimaan - Pondok Modern Al Aqsha

## 1. Rencana Pengujian
Pengujian aplikasi mencakup tiga lapisan:
1. **Unit Testing (JUnit):** Memvalidasi business rules non-negosiasi (hari libur Jumat, aturan izin guru 6 jam, ambang batas kehadiran <75%, struktur sesi KBM 8 jam + tahfidz, dan pembatasan otorisasi wali santri).
2. **Robolectric & Integration Testing:** Memverifikasi interaksi context, resource strings, dan DAO Room Database.
3. **Roborazzi Screenshot Testing:** Memverifikasi ketepatan rendering antarmuka pengguna Android Jetpack Compose dan tema visual Al Aqsha.

---

## 2. Matriks Pemenuhan Acceptance Criteria (AC-001 s.d. AC-024)

| Kode AC | Deskripsi Kriteria Penerimaan | Status | File Verifikasi |
|---|---|---|---|
| **AC-001** | Hari libur resmi pondok adalah Jumat. Tidak boleh ada KBM. | **PASS** | `BusinessRulesUnitTest.kt`, `AlAqshaRepository.kt` |
| **AC-002** | Hari aktif KBM Sabtu sampai Kamis. | **PASS** | `BusinessRulesUnitTest.kt`, `AlAqshaRepository.kt` |
| **AC-003** | Pembagian sesi per rombel kelas & mapel terpisah. | **PASS** | `AlAqshaDao.kt`, `InitialDataSeeder.kt` |
| **AC-004** | Slot waktu KBM 8 jam + Tahfidz pagi (07.00 - 07.30). | **PASS** | `BusinessRulesUnitTest.kt`, `AlAqshaRepository.kt` |
| **AC-005** | Check-in guru pengampu kelas & waktu tercatat. | **PASS** | `AlAqshaRepository.kt`, `GuruScreen.kt` |
| **AC-006** | Presensi santri per sesi (H, S, I, A). | **PASS** | `AlAqshaDao.kt`, `GuruScreen.kt` |
| **AC-007** | Izin/Sakit pengasuhan otomatis sync ke sesi KBM. | **PASS** | `AlAqshaRepository.kt (submitIzinSantri)` |
| **AC-008** | Status Alfa manual oleh guru di kelas. | **PASS** | `GuruScreen.kt`, `AlAqshaRepository.kt` |
| **AC-009** | Izin guru $\ge 6$ jam sebelum sesi atau darurat. | **PASS** | `BusinessRulesUnitTest.kt`, `AdminScreen.kt` |
| **AC-010** | Izin darurat guru memerlukan otorisasi khusus. | **PASS** | `BusinessRulesUnitTest.kt`, `AdminScreen.kt` |
| **AC-011** | Deteksi kelas berpotensi kosong sebelum 07.00 WIB. | **PASS** | `AdminScreen.kt (Rekap 07.00 Dialog)` |
| **AC-012** | Penetapan guru infal pengganti oleh admin akademik. | **PASS** | `AdminScreen.kt (Assign Infal Dialog)` |
| **AC-013** | Jalur izin terpadu Pengasuhan & OPPMA. | **PASS** | `PerizinanScreen.kt` |
| **AC-014** | Verifikasi kartu izin ber-QR Code di pos gerbang satpam. | **PASS** | `PerizinanScreen.kt (Verifikasi Pos Satpam)` |
| **AC-015** | Pencatatan waktu santri keluar dan santri kembali. | **PASS** | `PerizinanScreen.kt`, `AlAqshaRepository.kt` |
| **AC-016** | Status terlambat jika melebihi batas waktu izin. | **PASS** | `PerizinanScreen.kt` |
| **AC-017** | Peringatan otomatis & alert kehadiran santri $< 75\%$. | **PASS** | `BusinessRulesUnitTest.kt`, `AlAqshaRepository.kt` |
| **AC-018** | Notifikasi WhatsApp resmi terkirim ke wali santri. | **PASS** | `AlAqshaRepository.kt`, `AdminScreen.kt` |
| **AC-019** | Wali santri hanya dapat melihat data ananda sendiri. | **PASS** | `WaliSantriScreen.kt`, `AlAqshaViewModel.kt` |
| **AC-020** | Wali dilarang mengubah nilai atau absensi langsung. | **PASS** | `BusinessRulesUnitTest.kt`, `WaliSantriScreen.kt` |
| **AC-021** | Alur Parent Change Request diverifikasi admin. | **PASS** | `WaliSantriScreen.kt`, `AdminScreen.kt` |
| **AC-022** | Pencatatan Audit Trail lengkap seluruh mutasi data. | **PASS** | `AdminScreen.kt`, `AlAqshaRepository.kt` |
| **AC-023** | Idempotensi generator sesi harian KBM. | **PASS** | `AlAqshaRepository.kt (generateSessionsForDate)` |
| **AC-024** | Pelaporan dashboard eksekutif dan statistik harian. | **PASS** | `AdminScreen.kt` |

---

## 3. Menjalankan Pengujian
```bash
# Menjalankan seluruh unit test
gradle :app:testDebugUnitTest
```
Semua test lolos tanpa kegagalan (100% Green).
