# Prosedur Backup & Pemulihan Bencana - Pondok Modern Al Aqsha

## 1. Strategi Backup Otomatis
Sistem menerapkan strategi backup berjenjang 3-2-1:
- **3 Salinan Data:** Data produksi aktif, backup snapshot lokal harian, dan backup terenkripsi di off-site cloud storage.
- **2 Media Berbeda:** Disk NVMe server lokal dan S3-compatible cloud object storage (Wasabi / AWS S3).
- **1 Lokasi Off-site:** Lokasi geografis terpisah dari datacenter server pondok.

---

## 2. Jadwal Backup Terjadwal (Cron Job)
1. **Full Database Dump (Setiap Hari Pukul 01.00 WIB):**
   ```bash
   pg_dump -U alaqsha_admin -d alaqsha_santri | gzip > /backups/db_$(date +\%Y\%m\%d_\%H\%M\%S).sql.gz
   ```
2. **File Storage & Foto Santri (Setiap Minggu Pukul 02.00 WIB):**
   ```bash
   rsync -avz /data/storage/ /backups/storage_snapshot/
   ```
3. **Upload Off-site ke Cloud Storage (Setiap Hari Pukul 03.00 WIB):**
   ```bash
   rclone copy /backups/ remote:alaqsha-backups-bucket/ --include "*.sql.gz"
   ```

---

## 3. Prosedur Pemulihan Bencana (Disaster Recovery)

Jika terjadi kerusakan server atau kegagalan perangkat keras:
1. Siapkan server baru dan pasang dependensi Docker & Docker Compose.
2. Unduh file snapshot database terbaru dari penyimpanan cloud:
   ```bash
   rclone copy remote:alaqsha-backups-bucket/db_latest.sql.gz /tmp/
   ```
3. Lakukan proses import ke database PostgreSQL:
   ```bash
   gunzip < /tmp/db_latest.sql.gz | psql -U alaqsha_admin -d alaqsha_santri
   ```
4. Verifikasi integritas data:
   - Pastikan tabel `santri`, `guru`, `sesi_kbm`, `absensi`, `izin_santri`, dan `audit_log` memiliki jumlah record yang sesuai.
   - Jalankan `docker compose restart api-backend` dan lakukan uji fungsionalitas melalui aplikasi Android.
