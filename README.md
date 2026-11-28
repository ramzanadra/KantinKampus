# KANTINKAMPUS – Aplikasi Android Katalog & Pemesanan Makanan Kantin Kampus

> **Tugas:** Ujian Akhir Semester (UAS) – Mobile Programming  
> **Nama Mahasiswa:** Ramza Nadra Syaf  
> **NIM:** 240170124  
> **Platform / Bahasa:** Android (Kotlin)  
> **Arsitektur:** Model-View-ViewModel (MVVM)  
> **Design Pattern:** Material Design 3  

---

## 📱 Tentang Aplikasi

**KantinKampus** adalah aplikasi Android berbasis Kotlin yang dirancang untuk mempermudah mahasiswa dalam melihat katalog menu makanan dan minuman, mencari menu favorit berdasarkan kategori dan harga, memesan makanan secara online dengan sistem antrean/pengambilan di kantin kampus, serta menemukan lokasi stan atau outlet kantin menggunakan peta digital (Google Maps SDK).

Aplikasi dilengkapi sistem **Multi-Role Authentication** (Mahasiswa sebagai `USER` dan Pengelola Kantin sebagai `ADMIN`), mendukung operasi CRUD lengkap untuk katalog menu, unggah foto makanan dengan Android Photo Picker, keranjang belanja dengan penghitungan subtotal & total otomatis, serta pelacakan riwayat pesanan dengan 5 tahapan status transaksi.

---

## 🚀 Fitur Utama

### 1. Autentikasi Pengguna (Firebase & Offline-Resilient)
- **Registrasi Akun Baru:** Validasi form ketat (format email, panjang kata sandi minimal 6 karakter, kesesuaian konfirmasi kata sandi).
- **Login Mahasiswa & Pengelola:** Sesi tersimpan persisten (tidak logout saat aplikasi ditutup).
- **Lupa Kata Sandi:** Fitur reset password via email.
- **Pintasan Demo UAS:** Tombol masuk instan untuk peran Mahasiswa (`USER`) dan Pengelola Kantin (`ADMIN`) guna memudahkan pengujian saat presentasi sidang/demo UAS.
- **Role Switcher:** Pilihan beralih peran langsung dari tab Profil untuk memperagakan alur user dan admin tanpa perlu login ulang.

### 2. Beranda & Katalog Menu
- Sapaan personal kepada mahasiswa.
- Banner promo makan hemat kantin.
- Pintasan cepat peta lokasi kantin kampus.
- Filter cepat kategori menu (*Semua, Makanan, Minuman, Camilan, Paket Hemat*).
- Daftar menu populer & rekomendasi makanan.
- **Fitur Pencarian & Filter Katalog Lengkap:**
  - Pencarian nama menu secara *real-time*.
  - Filter rentang harga (Harga Minimum & Maksimum).
  - Pengurutan harga (Termurah, Termahal, Nama A-Z).
  - *Empty State* responsif apabila hasil pencarian atau menu tidak ditemukan.

### 3. Detail Menu & Pemesanan
- Tampilan foto produk makanan berkualitas tinggi dengan Glide.
- Informasi nama makanan, kategori, harga, nama stan/outlet kantin, status ketersediaan (*Tersedia / Habis*), dan deskripsi porsi.
- Kontrol jumlah pemesanan (*stepper* +/-) dengan penghitungan harga seketika.
- Tombol *Tambah ke Keranjang* dengan konfirmasi Snackbar interaktif.

### 4. Keranjang Belanja & Checkout
- Daftar menu pesanan dengan foto, harga satuan, jumlah item, dan subtotal.
- Penambahan/pengurangan jumlah item dan tombol hapus dengan dialog konfirmasi.
- Tombol *Kosongkan Keranjang* dengan proteksi konfirmasi.
- Ringkasan total pembayaran transaksi.
- Halaman *Checkout* dengan rincian pesanan, kolom catatan untuk penjual (*contoh: sambal dipisah, es sedikit*), dan metode pembayaran *Tunai di Kantin*.
- Status awal pesanan: `MENUNGGU`.

### 5. Riwayat & Pelacakan Pesanan
- Daftar riwayat pesanan mahasiswa lengkap dengan kode pesanan unik (contoh: `#KK819201`), tanggal/waktu transaksi, ringkasan item, dan total bayar.
- *Status Badge* dinamis dengan palet warna khusus:
  - 🟡 `MENUNGGU`
  - 🔵 `DIPROSES`
  - 🟣 `SIAP DIAMBIL`
  - 🟢 `SELESAI`
  - 🔴 `DIBATALKAN`
- **Khusus Pengelola Kantin (Admin):** Kemampuan memperbarui status pesanan mahasiswa secara *real-time*.

### 6. Peta Lokasi Kantin (Google Maps SDK)
- Integrasi Google Maps menampilkan lokasi stan dan outlet kuliner di lingkungan kampus:
  - *Kantin Utama Gedung Kuliah Bersama*
  - *Stan Ayam Geprek & Penyetan Bu Sri*
  - *Warung Barokah Nasi & Mie*
  - *Kedai Minuman & Kopi Kampus*
  - *Pojok Snack & Dimsum Mahasiswa*
- Marker interaktif dan daftar stan dengan jam operasional.
- Tombol **Petunjuk Arah (Navigasi)** yang terintegrasi dengan Google Maps navigasi.
- Penanganan izin lokasi saat *runtime* yang aman (penolakan izin tidak menyebabkan *crash*).
- Tampilan cadangan (*fallback state*) ramah pengguna apabila layanan Google Play tidak aktif.

### 7. Manajemen Menu Kantin (CRUD Admin)
- **CREATE:** Menambahkan menu baru lengkap dengan nama, harga, kategori, outlet, deskripsi, status ketersediaan, dan foto makanan menggunakan Android Photo Picker.
- **READ:** Menampilkan seluruh menu dalam daftar terstruktur.
- **UPDATE:** Mengedit data menu yang sudah ada, mengubah harga, deskripsi, atau foto.
- **DELETE:** Menghapus menu dari sistem dengan dialog konfirmasi keamanan.
- **TOGGLE AVAILABILITY:** Saklar cepat untuk mengubah status menu menjadi *Habis* atau *Tersedia*.

---

## 🏗️ Arsitektur & Struktur Proyek

Menggunakan arsitektur **MVVM (Model-View-ViewModel)** dengan pemisahan lapisan data dan UI secara bersih:

```
com.ramza.kantinkampus/
├── data/
│   ├── model/           # User, MenuItem, Outlet, Order, OrderItem, CartItem
│   └── repository/      # AuthRepository, MenuRepository, OrderRepository, OutletRepository, CartRepository
├── ui/
│   ├── splash/          # SplashActivity
│   ├── auth/            # LoginActivity, RegisterActivity, ForgotPasswordActivity
│   ├── main/            # MainActivity (BottomNavigationView)
│   ├── home/            # HomeFragment
│   ├── catalog/         # CatalogFragment
│   ├── detail/          # DetailMenuActivity
│   ├── cart/            # CartFragment
│   ├── checkout/        # CheckoutActivity
│   ├── orders/          # OrdersFragment, OrderDetailActivity
│   ├── maps/            # MapsActivity (Google Maps SDK)
│   ├── profile/         # ProfileFragment, EditProfileActivity
│   └── admin/           # AdminMenuActivity, AddEditMenuActivity, AdminOrdersActivity
├── viewmodel/           # AuthViewModel, MenuViewModel, CartViewModel, OrderViewModel, OutletViewModel
├── adapter/             # MenuAdapter, CategoryAdapter, CartAdapter, OrderAdapter, OrderItemAdapter, OutletAdapter, AdminMenuAdapter
├── utils/               # CurrencyUtils, DateUtils, PreferenceHelper, Resource, SeedData
└── KantinKampusApp.kt   # Application class
```

---

## 🎨 Palet Warna & Desain

| Elemen | Keterangan | Kode Warna |
|---|---|---|
| **Primary** | Hijau Kampus Tua | `#176B45` |
| **Primary Dark** | Hijau Gelap | `#104C33` |
| **Secondary** | Oranye Segar | `#FF9F43` |
| **Background** | Putih Kehijauan Bersih | `#F7FAF7` |
| **Surface** | Putih Bersih | `#FFFFFF` |
| **Text Primary** | Hijau Gelap Pekat | `#1C2922` |
| **Text Secondary** | Abu-abu Netral | `#78847D` |
| **Success** | Hijau Berhasil | `#2E9D61` |
| **Error** | Merah Peringatan | `#D94343` |

Semua teks UI tersimpan rapi di dalam `res/values/strings.xml` tanpa adanya string *hardcoded* pada kode program Kotlin maupun layout XML.

---

## ⚙️ Petunjuk Menjalankan Proyek

### Kebutuhan Sistem
- Android Studio Ladybug / Meerkat atau yang lebih baru.
- JDK 17 (Java 17).
- Android SDK Platform 35 / 37 (Minimum SDK: 24 - Android 7.0 Nougat).

### Langkah-langkah
1. Buka folder proyek `UAS-RAMZA` di **Android Studio**.
2. Biarkan Gradle melakukan sinkronisasi otomatis.
3. Jalankan aplikasi pada Emulator atau Perangkat Fisik Android dengan menekan tombol **Run (Shift + F10)**.
4. Untuk merakit berkas APK Debug melalui terminal:
   ```bash
   ./gradlew assembleDebug
   ```
   Berkas APK tersimpan di: `app/build/outputs/apk/debug/app-debug.apk`

---

## 📋 Skenario Demonstrasi Ujian Akhir Semester (UAS)

1. **Buka Aplikasi:** Tampilan *Splash Screen* dengan logo KantinKampus dan identitas mahasiswa (Ramza Nadra Syaf - 240170124).
2. **Login Mahasiswa:** Masuk menggunakan form login atau tekan tombol pintasan *"Masuk Sebagai Mahasiswa (User)"*.
3. **Eksplorasi Beranda:** Lihat promo makan hemat, kategori makanan, dan menu populer.
4. **Buka Katalog Menu:** Lakukan pencarian nama makanan (*contoh: "Ayam"*), coba filter kategori (*Minuman, Camilan*), serta filter rentang harga.
5. **Detail Menu & Masuk Keranjang:** Buka salah satu makanan, atur jumlah pesanan, dan tambahkan ke keranjang belanja.
6. **Keranjang & Checkout:** Masuk ke tab Keranjang, sesuaikan jumlah porsi, lanjut ke halaman Checkout, tulis catatan (*contoh: "Sambal dipisah"*), lalu buat pesanan.
7. **Riwayat Pesanan:** Buka tab Pesanan untuk melihat status pesanan baru (`MENUNGGU`).
8. **Google Maps:** Buka menu *Peta Lokasi Kantin*, lihat marker lokasi stan di kampus dan tombol petunjuk arah.
9. **Masuk Sebagai Pengelola Kantin (Admin):** Buka tab Profil, gunakan tombol *Ganti Peran* atau logout lalu masuk sebagai Admin.
10. **CRUD Menu:**
    - Tambah menu baru (*Create*) dan pilih foto dari galeri.
    - Ubah ketersediaan menu (*Toggle Availability*).
    - Edit informasi menu (*Update*).
    - Hapus menu dengan konfirmasi (*Delete*).
11. **Kelola Status Pesanan:** Buka menu *Kelola Semua Pesanan*, buka pesanan mahasiswa, lalu ubah status dari `MENUNGGU` menjadi `DIPROSES` atau `SIAP DIAMBIL`.

---
*Proyek dikembangkan oleh Ramza Nadra Syaf (240170124) untuk pemenuhan tugas Ujian Akhir Semester (UAS) Mobile Programming.*
