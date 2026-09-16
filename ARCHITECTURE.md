# Arsitektur Sistem - Manajemen Santri Pondok Modern Al Aqsha

## 1. Ikhtisar Arsitektur
Sistem Informasi Manajemen Santri Pondok Modern Al Aqsha dibangun dengan arsitektur multi-layer:
- **Presentation Layer:** Jetpack Compose (Material Design 3) dengan dynamic theme (Emerald Green & Madinah Gold), accessible touch targets (> 48dp), responsive layout, dan localized status indicators.
- **State & ViewModel Layer:** `AlAqshaViewModel` memanfaatkan `StateFlow` dan `viewModelScope` untuk memaparkan data reaktif ke UI dan menangani asynchronous side-effects.
- **Domain & Business Logic Layer:** `AlAqshaRepository` berfungsi sebagai *Single Source of Truth* (SSOT) yang memvalidasi business rules (AC-001 hingga AC-024).
- **Data Persistence Layer:** Room Database (SQLite Engine) dengan Room KSP Processor, indeks relasional, transaksi atomic, dan fallback ke InitialDataSeeder untuk first-run bootstrapping.
- **API & External Integration Layer:** RESTful API Architecture (OpenAPI 3.0), Background Worker scheduler (WorkManager/Cron), dan WhatsApp Business API Notification Gateway (Idempotent Delivery Log).

---

## 2. Diagram Alur Data & Komponen

```
[ Wali Santri / Asatidz / Admin / Satpam ]
                   │
                   ▼
       [ Jetpack Compose Views ]
  (AdminScreen, GuruScreen, PerizinanScreen, WaliSantriScreen)
                   │
                   ▼
        [ AlAqshaViewModel ]
  (StateFlow<List<...>>, Events, Action Dispatchers)
                   │
                   ▼
       [ AlAqshaRepository ] ◄─── Single Source of Truth
  (Business Rules Enforcement, Idempotency Guards, Reconciliation)
       │              │               │
       ▼              ▼               ▼
[ AlAqshaDao ]  [ Auto Scanner ]  [ WhatsApp Adapter ]
       │         (<75% Alert)     (Official Template)
       ▼
 [ SQLite / Room ]
```

---

## 3. Aturan Bisnis Inti (Business Rules Enforcement)

### BR-001: Kalender Operasional Pondok
- Hari KBM aktif: **Sabtu s.d. Kamis**.
- Hari libur resmi pondok: **Jumat**. Generator sesi KBM secara eksplisit membatalkan pembuatan sesi pada hari Jumat (`return Pair(0, "Hari Jumat adalah hari libur...")`).

### BR-002: Struktur Sesi KBM
- **Tahfidz Pagi:** 07.00 - 07.30 WIB.
- **Jam 1:** 07.30 - 08.10 WIB.
- **Jam 2:** 08.10 - 08.50 WIB.
- **Jam 3:** 08.50 - 09.30 WIB.
- **Jam 4:** 09.30 - 10.10 WIB.
- *Istirahat Pagi (Non-Sesi):* 10.10 - 10.50 WIB.
- **Jam 5:** 10.50 - 11.30 WIB.
- **Jam 6:** 11.30 - 12.10 WIB.
- *Ishoma (Non-Sesi):* 12.10 - 13.40 WIB.
- **Jam 7:** 13.40 - 14.20 WIB.
- **Jam 8:** 14.20 - 15.00 WIB.

### BR-003: Rekonsiliasi Otomatis Status Presensi (Single Source of Truth)
Jika santri mendapatkan persetujuan izin dari Bagian Pengasuhan Santri (Status: `IZIN`) atau OPPMA (Status: `SAKIT` atau `DISPENSASI`), `AlAqshaRepository` secara otomatis memperbarui tabel `absensi` untuk seluruh sesi KBM yang beririsan dengan rentang tanggal tersebut menjadi status `I` (Izin) atau `S` (Sakit), mencatat `disetujuiOleh` dan waktu otorisasi. Guru tidak perlu memasukkan kembali status izin secara manual.

### BR-004: Validasi 6 Jam Izin Guru
Asatidz yang berhalangan hadir wajib mengajukan izin sekurang-kurangnya 6 jam sebelum jam sesi pertama dimulai. Pengajuan dengan selisih waktu $< 6$ jam secara otomatis ditolak oleh sistem, kecuali diberi flag `isEmergency = true` dengan otorisasi khusus Kepala Biro Akademik KMI.

### BR-005: Ambang Batas 75% Kehadiran & WhatsApp Notification
Sistem secara otomatis menghitung:
$$\text{Persentase Kehadiran} = \frac{\text{Jumlah Hadir}}{\text{Total Sesi Diikuti}} \times 100\%$$
Bila persentase $< 75\%$, sistem menetapkan status peringatan `PERLU_PERHATIAN`, menambahkan audit trail, dan memicu pengiriman pesan WhatsApp resmi ke nomor wali santri.
