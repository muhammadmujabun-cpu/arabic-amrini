# Dokumentasi REST API - Manajemen Santri Pondok Modern Al Aqsha

## 1. Konvensi Dasar
- **Base URL Production:** `https://api.santri.alaqsha.sch.id/v1`
- **Format Pertukaran:** JSON (`Content-Type: application/json; charset=utf-8`)
- **Autentikasi:** Bearer Token JWT pada header `Authorization: Bearer <token>`
- **Response Format Standar:**
```json
{
  "success": true,
  "statusCode": 200,
  "message": "Operasi berhasil dilakukan",
  "data": { ... },
  "meta": {
    "timestamp": "2026-09-16T08:00:00Z",
    "requestId": "REQ-7281928"
  }
}
```

---

## 2. Ringkasan Endpoint

### Autentikasi & Profil
- `POST /v1/auth/login` - Autentikasi pengguna berdasarkan peran (Admin, Guru, Pengasuhan, Satpam, Wali Santri).
- `GET /v1/auth/me` - Mendapatkan informasi profil pengguna yang sedang login.

### Master Santri & Akademik
- `GET /v1/santri` - Mendapatkan daftar santri terdaftar (mendukung paginasi, filter kelas, dan status).
- `GET /v1/santri/{id}` - Mendapatkan detail data santri lengkap.
- `GET /v1/santri/{id}/rekap` - Rekapitulasi kehadiran, nilai, dan catatan pembinaan.

### Sesi KBM & Presensi
- `GET /v1/kbm/sesi?tanggal=YYYY-MM-DD` - Mendapatkan daftar seluruh sesi KBM pada tanggal tertentu.
- `POST /v1/kbm/generate-sesi` - Generator sesi KBM harian (Idempotent; memblokir hari Jumat).
- `POST /v1/kbm/sesi/{id}/checkin` - Guru pengampu/infal melakukan check-in kehadiran di kelas.
- `POST /v1/kbm/sesi/{id}/infal` - Administrator menetapkan guru infal pengganti.
- `POST /v1/kbm/sesi/{id}/absensi` - Pencatatan presensi santri (Hadir, Sakit, Izin, Alfa).

### Perizinan Multi-Pintu & Pos Gerbang
- `POST /v1/perizinan` - Pengajuan surat izin keluar/pulang santri (Pengasuhan atau OPPMA).
- `POST /v1/perizinan/{id}/approve` - Otorisasi persetujuan surat izin (otomatis rekonsiliasi ke tabel presensi sesi KBM).
- `POST /v1/perizinan/verifikasi-gerbang` - Petugas pos satpam memverifikasi token QR Code santri (Keluar / Masuk Kompleks).

### Izin Guru & Aturan 6 Jam
- `POST /v1/guru/izin` - Pengajuan izin asatidz (Enforcement: $\ge 6$ jam sebelum sesi atau flag `isEmergency`).

### Background Automation & Pemindaian Kehadiran
- `POST /v1/automation/low-attendance-scan` - Pemindaian bulanan kehadiran santri $< 75\%$ dan pengiriman notifikasi WhatsApp ke wali santri.
- `GET /v1/whatsapp/logs` - Riwayat pengiriman notifikasi WhatsApp resmi.

### Portal Wali Santri & Pengajuan Perubahan Data (RULE-16)
- `GET /v1/wali/ananda` - Mengakses data ananda yang terikat secara privat.
- `POST /v1/wali/biodata-request` - Mengajukan permohonan perbaikan data nomor telepon/alamat wali.
- `POST /v1/admin/biodata-request/{id}/action` - Administrator menyetujui atau menolak permohonan.
