# Loopln Android

**Loopln** adalah aplikasi mobile berbasis Android yang dirancang untuk membantu anak muda dan mahasiswa merencanakan aktivitas bersama teman, mengelola pengeluaran, menemukan tempat menarik, hingga mengabadikan momen kebersamaan dalam satu platform.

Loopln menghadirkan berbagai fitur untuk mendukung pengalaman sosial yang lebih praktis, interaktif, dan menyenangkan.

## ✨ Fitur Utama

| Fitur | Deskripsi |
|---|---|
| **Hangout Planner** | Merencanakan, mengubah, dan mengorganisasi agenda kegiatan bersama teman (judul, tanggal, waktu, lokasi, peserta), tersinkron real-time ke Firestore. |
| **Split Bill** | Membagi pengeluaran bersama secara praktis dan transparan, mendukung mode bagi rata/manual, folder tagihan, status lunas/pending per peserta, dan tersinkron real-time ke Firestore. |
| **Wishlist** | Mengelola daftar keinginan bersama teman (tambah, edit, tandai selesai, hapus), tersinkron real-time ke Firestore. |
| **Loop Diary** | Mengambil foto langsung dari kamera in-app (crop persegi, kompresi otomatis), menyimpan koleksi foto lokal & galeri, caption, serta sinkronisasi otomatis ke Firestore + upload ke Cloudinary. |
| **Memory Recap** | Menampilkan rangkuman kenangan dalam tampilan kalender atau grid berdasarkan bulan/tahun, lengkap dengan detail foto, hapus foto, dan pemilih periode video. Dapat mengekspor slideshow menjadi video MP4 (720×720) untuk diputar, disimpan ke Galeri (`Movies/Loopln`), dan dibagikan, dengan pengatur kecepatan **1x, 2x, 3x** (1x = 1 foto per detik, 2x/3x dipercepat dari base tersebut) untuk preview dan hasil ekspor. Tersedia shortcut share ke Instagram, TikTok, WhatsApp, dan menu lain dengan logo asli TikTok & WhatsApp serta caption otomatis "Ayo join LoopIn! Diary foto bareng teman-teman, recap-nya jadi video. Segera hadir di Play Store". |
| **Spin Wheel (Random Picker)** | Membantu menentukan pilihan secara acak dari daftar opsi buatan pengguna, dengan riwayat hasil dan sinkronisasi real-time ke Firestore. |

## 🛠️ Teknologi yang Digunakan

- **Programming Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Backend & Cloud Services:** Firebase
    - Firebase Authentication (anonymous auth)
    - Cloud Firestore (real-time listener sinkronisasi grup)
- **Media & Storage:** Cloudinary (upload & optimasi foto), MediaCodec + MediaMuxer (encoding video MP4 di perangkat)
- **Admin Dashboard:** Web-based application yang terintegrasi dengan Firebase.
- **Development Environment:** Android Studio
- **Target Platform:** Android

## 🚀 Getting Started

Ikuti langkah-langkah berikut untuk menjalankan proyek Loopln di lingkungan lokal.

### 1. Clone Repository

```bash
git clone https://github.com/mrassegaf21/loopln-android.git
cd loopln-android
```

### 2. Checkout Branch Develop

Gunakan branch `develop` sebagai branch utama untuk pengembangan fitur.

```bash
git checkout develop
git pull origin develop
```

### 3. Konfigurasi Firebase

Pastikan file konfigurasi Firebase berikut tersedia:

```text
app/
└── google-services.json
```

File `google-services.json` diperoleh melalui Firebase Console atau distribusi konfigurasi privat tim.

**Catatan:** File konfigurasi yang bersifat privat tidak boleh diunggah ke repository publik.

### 4. Jalankan Aplikasi

1. Buka folder proyek menggunakan Android Studio.
2. Tunggu hingga proses Gradle Sync selesai.
3. Pastikan konfigurasi SDK dan dependency telah terpenuhi.
4. Jalankan aplikasi menggunakan emulator atau perangkat Android.

## 🌿 Branching Strategy

Proyek Loopln menggunakan Git Flow sederhana untuk menjaga keteraturan pengembangan dan integrasi kode antaranggota tim.

| Branch | Fungsi |
|---|---|
| `main` | Branch utama untuk versi aplikasi yang stabil dan siap dirilis. |
| `develop` | Branch integrasi seluruh fitur sebelum masuk ke versi rilis. |
| `feature/<nama-fitur>` | Branch khusus untuk mengembangkan fitur tertentu. |

**Contoh nama feature branch:**

```text
feature/group-system
feature/split-bill
feature/loop-diary
feature/hangout-planner
```

### Commit Convention

Gunakan format commit yang konsisten agar riwayat perubahan mudah dipahami.

| Prefix | Penggunaan |
|---|---|
| `feat:` | Menambahkan fitur baru. |
| `fix:` | Memperbaiki bug atau kesalahan. |
| `refactor:` | Merapikan atau memperbaiki struktur kode. |
| `style:` | Mengubah tampilan atau format kode tanpa mengubah logika. |
| `docs:` | Memperbarui dokumentasi. |
| `chore:` | Melakukan konfigurasi atau pemeliharaan proyek. |

Contoh:

```bash
feat: add group invite code flow
fix: handle split bill remainder
docs: update project documentation
chore: setup firebase bom
```

### Pull Request Rules

Untuk menjaga kualitas dan stabilitas kode, seluruh anggota tim wajib mengikuti ketentuan berikut:

- Tidak melakukan push langsung ke branch `main` maupun `develop`.
- Setiap fitur dikembangkan melalui feature branch masing-masing.
- Perubahan kode harus diajukan melalui Pull Request (PR).
- Setiap PR wajib mendapatkan minimal satu reviewer sebelum di-merge.
- Pastikan perubahan tidak merusak fitur yang sudah tersedia.
- Branch `main` hanya menerima integrasi dari `develop` melalui Pull Request pada tahap rilis.

## 👥 Team Responsibilities

Pengembangan Loopln melibatkan empat anggota tim dengan pembagian tanggung jawab sebagai berikut.

### 1. Project Lead & Backend/Firebase

- Melakukan inisialisasi repository dan konfigurasi proyek Android Studio.
- Mengelola Firebase Console dan Security Rules.
- Merancang struktur Cloud Firestore dan Data Class.
- Mengembangkan Repository dan ViewModel dasar.
- Mengembangkan sistem grup dan manajemen anggota.
- Mengembangkan fitur Split Bill dan Expense History.
- Mengkoordinasikan rapat dan progres mingguan tim.
- Melakukan review Pull Request.
- Mengelola dokumentasi proyek.

### 2. Frontend Developer A — Core UI

- Mengembangkan tema aplikasi dan reusable components menggunakan Jetpack Compose.
- Mengimplementasikan navigasi utama menggunakan Bottom Navigation dan NavHost.
- Mengembangkan halaman Home.
- Mengembangkan fitur Hangout Planner.
- Mengembangkan Places / Bucket List dan Wishlist.
- Mengembangkan fitur Random Picker.

### 3. Frontend Developer B — Social & Media

- Mengintegrasikan Firebase Storage dan fitur kompresi foto.
- Mengelola permission kamera dan penyimpanan.
- Mengembangkan timeline dan real-time listener.
- Mengembangkan fitur Loop Diary, termasuk pelaporan konten.
- Mengembangkan fitur Mini Polling.
- Mengembangkan fitur Memory Recap.

### 4. UI/UX Designer, Admin Dashboard & Quality Assurance

- Membuat wireframe dan prototype menggunakan Figma.
- Menyusun design system dan aset visual aplikasi.
- Mengembangkan Admin Dashboard berbasis web.
- Melakukan pengujian aplikasi dan pelacakan bug melalui GitHub Issues.
- Menyiapkan Privacy Policy dan dokumentasi Data Safety.
- Berkolaborasi dengan Project Lead dalam proses publikasi aplikasi, termasuk persiapan dan pengunggahan AAB ke Google Play Console.

## 📌 Development Notes

- Seluruh pengembangan Android dilakukan menggunakan Kotlin dan Jetpack Compose.
- Firebase digunakan sebagai layanan backend dan penyimpanan data aplikasi.
- Setiap anggota bertanggung jawab terhadap fitur sesuai pembagian tugas, dengan tetap memperhatikan integrasi antarmodul.
- Setiap perubahan harus melalui proses review sebelum diintegrasikan ke branch utama pengembangan.

---

**Loopln Android** — Plan Together, Share Moments, Create Memories.