# 🛡️ SSEB-AI — Sistem Surat Elektronik Berbasis AI (Naskah Dinas KEP/868)

Platform penyusunan **naskah dinas baku** (Nota Dinas, Telaahan Staf, Kertas Karya Acuan Sesko, dan Laporan Kemajuan Belanja Modal) menggunakan **LLM lokal (Ollama)** dengan ekspor **PDF** dan **DOCX** sesuai **KEP/868/IX/2022 — Petunjuk Referensi Tata Tulis Militer di Lingkungan TNI**.

Berjalan 100% **on-premise / air-gapped**. Tersedia melalui **Web Studio**, **API REST**, **Bot Telegram**, dan **Aplikasi Android**.

---

## 🌟 Fitur Utama

### Jenis Naskah
| Naskah | Acuan Format | Mode AI |
|---|---|---|
| **Nota Dinas** | KEP/868 (kop, nomor, Kepada Yth/Dari/Perihal, dasar `a., b.`, isi bernomor, tembusan sejajar nama pejabat) | Penyusunan isi poin & sub-poin |
| **Telaahan Staf** | KEP/868 Contoh 26 (Persoalan, Praanggapan, Fakta, Analisis, Kesimpulan, Saran) | Pengembangan tiap pasal |
| **Kertas Karya Acuan (KKA) Sesko** | Perdan Sesko 2020 — Studi Kasus, Analisis MoE, Pemecahan Masalah (SOM) | Penyusunan seluruh bagian |
| **Laporan Kemajuan (LAPJU) Belanja Modal** | Surat pengantar (portrait) + matriks 13 kolom (landscape) | Tanpa AI — kalkulasi deterministik |

### Kemampuan Sistem
- **Web Studio interaktif** — kanvas kertas A4 dengan penyuntingan langsung (*inline editing*), Editor Redaksi Penuh, pratinjau margin, *autosave* draf di browser, dan *undo* hasil AI.
- **Ekspor PDF & DOCX** — PDF via `wkhtmltopdf` dan DOCX via `python-docx` (Nota Dinas dibangun deterministik sesuai margin & tipografi KEP/868: Arial 12pt, A4, T 20,3 / R 15,2 / B 12,7 / L 25,4 mm).
- **Ekspor langsung dari kanvas** — isi yang tampil/diedit di kanvas diekspor apa adanya tanpa memanggil ulang LLM.
- **RAG (Retrieval-Augmented Generation)** — referensi dari `fine-tune-dokumen/` dan `backend/app/knowledge/` (aturan tata naskah & anti-halusinasi).
- **Guardrail** — pembersihan istilah militer, *escape* HTML pada konten kustom (mencegah LFI/SSRF via wkhtmltopdf), dan penanda `llm_degraded` saat LLM gagal/timeout.
- **Arsip internal otomatis** — setiap berkas disalin ke `backend/output/direktori-<jenis>/` (nota_dinas, telaah_staff, kka_sesko, lapju, surat_biasa).
- **Basic Auth opsional** — seluruh endpoint data terlindungi bila `AUTH_USERNAME` & `AUTH_PASSWORD` diisi.
- **Bot Telegram** (opsional) dan **Aplikasi Android** (Kotlin + Jetpack Compose).

---

## 🏗️ Arsitektur

```mermaid
flowchart LR
    W["Web Studio (index.html)"] -->|HTTP :8001| B["Backend FastAPI"]
    A["Aplikasi Android"] -->|HTTP intranet| B
    T["Bot Telegram"] --> B
    B -->|:11434| O["Ollama LLM Lokal"]
    B --> R["RAG Index"]
    B --> P["wkhtmltopdf → PDF"]
    B --> D["python-docx → DOCX"]
    P --> X["output/ + arsip internal"]
    D --> X
```

---

## 📁 Struktur Proyek

```
llm-surat-generator_v1/
├── backend/                       # Server FastAPI + Ollama
│   ├── app/
│   │   ├── main.py                # Aplikasi FastAPI, CORS, static, lifespan (arsip & Telegram)
│   │   ├── config.py              # Konfigurasi dari .env
│   │   ├── routers/               # surat.py, kajian.py, lapju.py, telaahan_staf.py
│   │   ├── schemas/               # Model Pydantic (kajian, lapju, telaahan_staf)
│   │   ├── services/              # llm, rag, pdf, docx, guardrail, archive, telegram_bot
│   │   ├── templates/             # Template HTML (Jinja2) & DOCX naskah
│   │   └── knowledge/             # Aturan tata naskah & anti-halusinasi (RAG)
│   ├── static/                    # Web Studio (index.html, fonts/, logo)
│   ├── output/                    # Berkas hasil + direktori arsip internal
│   ├── .env.example
│   ├── requirements.txt
│   └── run.py                     # Peluncur server (port 8001)
├── frontend/index.html            # Salinan Web Studio (identik dengan backend/static)
├── android/                       # Aplikasi Android (Kotlin + Jetpack Compose)
├── fine-tune-dokumen/             # Dokumen referensi (KEP/868, contoh Nota Dinas)
├── deploy/README-HTTPS.md         # Panduan HTTPS / reverse proxy
├── PANDUAN_MENJALANKAN_SERVER_DAN_APLIKASI.md
├── PRD.md · PRODUCT.md · ROADMAP.md · PROGRESS.md
└── README.md
```

---

## 🧰 Prasyarat

| Komponen | Versi | Keterangan |
|---|---|---|
| Python | 3.11+ | Runtime backend |
| Ollama | Terbaru | Mesin inferensi LLM lokal |
| Model LLM | mis. `qwen2.5:14b` | Atur via `OLLAMA_MODEL` |
| wkhtmltopdf | 0.12.6+ | Konversi HTML → PDF |
| Android Studio + JDK 17 | — | Opsional, untuk build APK |

---

## 🚀 Cara Menjalankan

### 1. Siapkan backend

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
copy .env.example .env      # sesuaikan nilainya
```

Konfigurasi penting di `backend/.env`:

| Variabel | Default | Keterangan |
|---|---|---|
| `PORT` | `8001` | Port server |
| `OLLAMA_HOST` | `http://localhost:11434` | Alamat Ollama |
| `OLLAMA_MODEL` | `qwen2.5:14b` | Model LLM |
| `WKHTMLTOPDF_PATH` | `C:\Program Files\wkhtmltopdf\bin\wkhtmltopdf.exe` | Lokasi wkhtmltopdf |
| `RAG_ENABLED` | `true` | Aktifkan RAG |
| `AUTH_USERNAME` / `AUTH_PASSWORD` | kosong | Isi keduanya untuk Basic Auth |
| `TELEGRAM_BOT_TOKEN` | kosong | Isi untuk mengaktifkan bot |

### 2. Jalankan Ollama

```powershell
ollama serve
ollama pull qwen2.5:14b
```

### 3. Jalankan server

```powershell
cd backend
.\.venv\Scripts\Activate.ps1
python run.py
```

Buka **http://localhost:8001/** untuk Web Studio.

- Health check: http://localhost:8001/api/health
- Dokumentasi API (bila auth nonaktif): http://localhost:8001/docs

> [!TIP]
> Buka Web Studio melalui `http://localhost:8001/`. Jika `index.html` dibuka langsung (`file://`) atau dari server statis lain, Web Studio otomatis mengarah ke `http://127.0.0.1:8001`. Alamat backend lain dapat dipaksa dengan parameter `?api=http://<host>:<port>`.

### 4. Aplikasi Android (opsional)

1. Buka folder `android/` di Android Studio dan tunggu *Gradle Sync*.
2. Jalankan di emulator atau perangkat (USB Debugging aktif).
3. Di menu **Pengaturan**, isi URL server: `http://10.0.2.2:8001/` (emulator) atau `http://192.168.x.x:8001/` (perangkat fisik).

---

## 🔌 Endpoint API Utama

| Metode | Endpoint | Fungsi |
|---|---|---|
| `GET` | `/api/health` | Status server (selalu terbuka) |
| `POST` | `/draft-nota-dinas` | Draf isi Nota Dinas via AI |
| `POST` | `/generate-nota-dinas` | Render Nota Dinas → PDF + DOCX |
| `POST` | `/draft-surat` · `/generate-surat` | Surat umum |
| `POST` | `/api/v1/kajian/draft` | Draf Telaahan Staf / KKA via AI |
| `POST` | `/api/v1/kajian/generate` | AI + render PDF + DOCX |
| `POST` | `/api/v1/kajian/render-pdf` | Render dari sections/editan tanpa AI |
| `POST` | `/api/v1/lapju/calculate` · `/draft` · `/generate` | Laporan Kemajuan Belanja Modal |
| `GET` | `/download/{id}` · `/download/{id}.docx` | Unduh PDF / DOCX |
| `GET` | `/preview-pdf/{id}` | Pratinjau PDF inline |
| `GET`/`POST` | `/rag/status` · `/rag/reindex` · `/rag/search` | Manajemen RAG |
| `GET`/`POST` | `/api/v1/archive/status` · `/api/v1/archive/sync` | Arsip internal |

---

## 🩺 Pemecahan Masalah

| Gejala | Penyebab & Solusi |
|---|---|
| `NetworkError when attempting to fetch resource` / status **Offline** | Server backend belum berjalan. Jalankan `python run.py` di `backend/`, lalu buka `http://localhost:8001/`. |
| Ekspor PDF gagal (500) | Periksa `WKHTMLTOPDF_PATH` di `.env`. |
| Draf AI berisi templat standar (`llm_degraded: true`) | Ollama tidak aktif/timeout atau model belum di-*pull*. Periksa `OLLAMA_HOST` & `OLLAMA_MODEL`. |
| `401 Unauthorized` | Basic Auth aktif — sertakan kredensial `AUTH_USERNAME`/`AUTH_PASSWORD`. |

Panduan lengkap: [PANDUAN_MENJALANKAN_SERVER_DAN_APLIKASI.md](PANDUAN_MENJALANKAN_SERVER_DAN_APLIKASI.md).

---

## 📄 Lisensi & Klasifikasi Data

Terbatas / Internal Satuan Operasional. 100% Air-Gapped & Offline Capable.
