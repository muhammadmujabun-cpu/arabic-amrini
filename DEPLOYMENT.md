# Panduan Deployment - Pondok Modern Al Aqsha

## 1. Persyaratan Sistem
- **Sistem Operasi:** Ubuntu Server 22.04 LTS atau RHEL 9
- **CPU & RAM:** Minimum 4 vCPU, 8 GB RAM (disarankan 16 GB untuk server produksi)
- **Penyimpanan:** 100 GB SSD NVMe
- **Perangkat Lunak:** Docker Engine 24+, Docker Compose v2, Nginx, Certbot (Let's Encrypt TLS)

---

## 2. Menjalankan dengan Docker Compose

### Langkah 1: Persiapan Environment File
Salin file konfigurasi lingkungan:
```bash
cp .env.example .env
nano .env
```

Pastikan variabel kredensial database dan WhatsApp gateway diisi dengan benar.

### Langkah 2: Menjalankan Kontainer
Jalankan seluruh service stack (Database PostgreSQL, Redis Cache, API Backend Server, dan Background Worker):
```bash
docker compose up -d --build
```

Periksa status kesehatan kontainer:
```bash
docker compose ps
docker compose logs -f api-backend
```

### Langkah 3: Konfigurasi Reverse Proxy Nginx & SSL
Pasang Nginx dan pasang sertifikat TLS Let's Encrypt:
```bash
sudo apt update && sudo apt install -y nginx certbot python3-certbot-nginx
sudo certbot --nginx -d santri.alaqsha.sch.id -d api.santri.alaqsha.sch.id
```

---

## 3. Menjalankan Aplikasi Android (Client Mobile)
1. Buka repositori pada Android Studio Ladybug atau lingkungan AI Studio Android.
2. Pastikan build variant disetel ke `debug` atau `release`.
3. Jalankan kompilasi APK:
```bash
gradle assembleRelease
```
4. Distribusikan file APK yang dihasilkan (`app/build/outputs/apk/release/app-release.apk`) kepada asatidz, pengasuhan, dan satpam gerbang.
