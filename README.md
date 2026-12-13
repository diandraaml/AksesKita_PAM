
# AksesKita — Ruang untuk Semua

AksesKita merupakan aplikasi mobile berbasis Android yang membantu masyarakat, khususnya penyandang disabilitas, menemukan informasi aksesibilitas tempat umum, memberikan ulasan, serta berinteraksi melalui komunitas inklusif.

Aplikasi ini dikembangkan untuk memenuhi Final Project mata kuliah Pengembangan Aplikasi Mobile (PAM).

## Fitur Utama

- **Autentikasi:** Register, login, logout, dan pengelolaan profil pengguna.
- **Dashboard:** Menampilkan tempat terbaru, komunitas, dan akses cepat menuju fitur utama.
- **Direktori Tempat:** CRUD tempat, pencarian, filter, sorting, pagination, dan upload foto.
- **Rating dan Ulasan:** Memberikan rating serta menambahkan, menampilkan, mengedit, dan menghapus ulasan.
- **Komunitas dan Group Chat:** Membuat dan mengedit komunitas, join dan leave, mengirim dan membaca pesan secara realtime, serta menghapus pesan sendiri.

## Tech Stack

- Kotlin & Jetpack Compose
- Material 3
- MVVM (ViewModel & Repository)
- StateFlow & Kotlin Coroutines
- Supabase Authentication, Database, Storage, dan Realtime
- Navigation Compose
- Coil

## Cara Menjalankan Aplikasi

1. Clone repository ini.
2. Buka project menggunakan Android Studio.
3. Tambahkan konfigurasi berikut pada file `local.properties`:

```properties
SUPABASE_URL=https://esgkstixmuwsayptexmq.supabase.co
SUPABASE_KEY=YOUR_PUBLISHABLE_KEY
```

4. Hubungi pengelola project untuk memperoleh publishable key.
5. Lakukan Gradle Sync.
6. Jalankan aplikasi pada emulator atau perangkat Android.

## Anggota Kelompok

| Nama | NIM | Fitur |
|---|---|---|
| Danish Hikham Rubyadi | 245150400111054 | Direktori Tempat |
| Prasetya Hafidz Ramadhan | 245150407111053 | Rating dan Ulasan |
| Diandra Amelia Hartanto | 245150401111046 | Komunitas dan Group Chat |

Program Studi Sistem Informasi  
Fakultas Ilmu Komputer  
Universitas Brawijaya — 2026
