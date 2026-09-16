# Kebijakan Keamanan Sistem - Pondok Modern Al Aqsha

## 1. Prinsip Keamanan & Otorisasi
Sistem mengadopsi prinsip *Least Privilege* dan *Defense in Depth*:
- **Role-Based Access Control (RBAC):**
  - `ADMIN`: Akses penuh konfigurasi master, rekap 07.00, penetapan guru infal, persetujuan permohonan biodata, dan jejak audit.
  - `GURU`: Akses terbatas pada kelas dan sesi yang diampu atau ditugaskan sebagai guru infal; pengajuan izin mengajar (aturan 6 jam).
  - `PENGASUHAN`: Otorisasi izin santri pulang dan keluar komplek.
  - `OPPMA`: Otorisasi izin santri sakit di asrama/klinik dan dispensasi kepengurusan organisasi.
  - `SATPAM`: Verifikasi token QR Code santri di pos gerbang (Check-Out / Check-In).
  - `WALI_SANTRI`: Hak akses baca privat hanya untuk ananda terhubung; dilarang mengubah nilai atau absensi secara langsung (RULE-16: wajib melalui pengajuan perubahan biodata).

## 2. Perlindungan Data Santri & Keluarga
- Nomor kontak wali santri dan alamat tempat tinggal dilindungi enkripsi saat istirahat (encryption-at-rest) dan saat transit (TLS 1.3).
- Token QR Code perizinan santri ditandatangani secara kriptografis (HMAC-SHA256) dengan masa kedaluwarsa dinamis untuk mencegah pemalsuan kartu izin keluar komplek.

## 3. Audit Trail & Immutabilitas Log (BR-008 & FR-AUD-001)
- Setiap perubahan status kehadiran, persetujuan izin, penetapan guru infal, dan permohonan biodata dicatat dalam tabel `audit_log`.
- Record log memuat identitas aktor, jenis tindakan, rincian sebelum-sesudah, timestamp terverifikasi server, dan IP address. Record audit log bersifat *append-only* (tidak dapat diubah atau dihapus).

## 4. Keamanan API & Session Management
- Menggunakan JWT (JSON Web Token) bertanda tangan RSA-256 dengan masa berlaku pendek (15 menit untuk access token) dan rotasi refresh token.
- Proteksi brute-force dengan Rate Limiting pada endpoint `/auth/login` (maksimal 5 kali percobaan per menit per alamat IP).
