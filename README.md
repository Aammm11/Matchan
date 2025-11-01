# Matchan POS - Point of Sale Android App

Matchan POS adalah aplikasi Point of Sale (POS) modern dengan tema matcha green yang dibangun menggunakan Android Studio Java dan Supabase sebagai backend.

## Fitur Utama

### 🔐 Sistem Autentikasi & Role
- **Login & Register**: Sistem autentikasi menggunakan Supabase Auth
- **3 Level Role**: Kasir, Manager, dan Super Admin dengan akses berbeda
- **Session Management**: Penyimpanan sesi pengguna dengan SharedPreferences
- **Role-Based Navigation**: Menu yang muncul sesuai dengan role pengguna

### 👤 Role & Permissions

#### 🟢 **Kasir (Cashier)**
- ✅ **Transaksi**: Proses penjualan dan pembayaran
- ✅ **Riwayat Transaksi**: Melihat riwayat transaksi sendiri
- ❌ Tidak bisa akses manajemen produk, kategori, user, atau laporan

#### 🟡 **Manager**
- ✅ **Semua fitur Kasir**
- ✅ **Manajemen Produk**: CRUD produk (tambah, edit, hapus, lihat)
- ✅ **Manajemen Kategori**: CRUD kategori produk
- ❌ Tidak bisa akses manajemen user atau laporan penjualan

#### 🔴 **Super Admin**
- ✅ **Semua fitur Manager**
- ✅ **Manajemen User**: CRUD user dan mengatur role
- ✅ **Laporan Penjualan**: Dashboard analytics dan reports
- ✅ **Akses penuh** ke semua fitur aplikasi

### 💰 Sistem Transaksi
- **Pilih Produk**: Interface untuk memilih produk dari daftar
- **Keranjang Belanja**: Menambah/mengurangi quantity produk
- **Input Customer**: Nama customer dan jumlah uang yang diterima
- **Kalkulasi Otomatis**: Subtotal dan kembalian dihitung otomatis
- **Proses Pesanan**: Menyimpan transaksi ke database

### 📦 Manajemen Produk (Manager & Super Admin)
- **Tambah Produk**: Menambahkan produk baru dengan kategori
- **Edit Produk**: Mengubah informasi produk yang sudah ada
- **Hapus Produk**: Menghapus produk dari database
- **Kategori Produk**: Organisasi produk berdasarkan kategori

### 🏷️ Manajemen Kategori (Manager & Super Admin)
- **Tambah Kategori**: Membuat kategori baru untuk produk
- **Edit Kategori**: Mengubah nama dan deskripsi kategori
- **Hapus Kategori**: Menghapus kategori yang tidak digunakan
- **Status Kategori**: Aktif/nonaktif kategori

### 👥 Manajemen User (Super Admin Only)
- **Tambah User**: Membuat akun user baru dengan role
- **Edit User**: Mengubah informasi dan role user
- **Toggle Status**: Aktifkan/nonaktifkan user
- **Hapus User**: Menghapus akun user

### 📊 Laporan Penjualan (Super Admin Only)
- **Sales Dashboard**: Ringkasan penjualan dalam periode tertentu
- **Filter Periode**: Pilih tanggal mulai dan akhir laporan
- **Metrics**: Total penjualan, transaksi, produk terjual, rata-rata
- **Export Data**: Generate laporan untuk analisis

### 📊 Riwayat Transaksi
- **Daftar Transaksi**: Menampilkan transaksi sesuai role
- **Detail Transaksi**: Informasi lengkap setiap transaksi
- **Filter by User**: Kasir hanya lihat transaksi sendiri

### 👤 Profile
- **Info Pengguna**: Email, nama lengkap, dan role
- **Role Display**: Menampilkan role pengguna saat ini
- **Logout**: Keluar dari aplikasi dan clear session

### 🎨 UI/UX Modern
- **Matcha Theme**: Tema hijau matcha yang menenangkan
- **Dynamic Navigation**: Menu berubah sesuai role pengguna
- **Material Design**: Mengikuti guidelines Material Design
- **Responsive Layout**: Tampilan yang responsive di berbagai ukuran layar

## Struktur Database Supabase

### Tabel Products
```sql
create table public.products (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  price numeric(12,2) not null,
  stock integer not null default 0,
  image_url text,
  created_at timestamp with time zone default now()
);
```

### Tabel Orders
```sql
create table public.orders (
  id uuid primary key default gen_random_uuid(),
  order_number text unique not null,
  customer_name text,
  subtotal numeric(12,2) not null default 0,
  cash numeric(12,2) not null default 0,
  change numeric(12,2) not null default 0,
  user_id uuid not null,
  created_at timestamp with time zone default now()
);
```

### Tabel Order Items
```sql
create table public.order_items (
  id uuid primary key default gen_random_uuid(),
  order_id uuid not null references public.orders(id) on delete cascade,
  product_id uuid not null references public.products(id),
  qty integer not null check (qty > 0),
  price numeric(12,2) not null
);
```

## Teknologi yang Digunakan

- **Android Studio**: IDE untuk pengembangan Android
- **Java**: Bahasa pemrograman utama
- **Supabase**: Backend as a Service (BaaS)
- **Retrofit**: HTTP client untuk API calls
- **Glide**: Library untuk loading gambar
- **Material Design Components**: UI components
- **RecyclerView**: Untuk menampilkan daftar data
- **ViewBinding**: Untuk binding view

## Arsitektur Aplikasi

```
app/
├── src/main/java/com/example/matchan/
│   ├── activities/          # Activity classes
│   │   ├── LoginActivity.java
│   │   ├── RegisterActivity.java
│   │   └── AddProductActivity.java
│   ├── fragments/           # Fragment classes
│   │   ├── ProductsFragment.java
│   │   ├── TransactionFragment.java
│   │   ├── HistoryFragment.java
│   │   └── ProfileFragment.java
│   ├── adapters/           # RecyclerView adapters
│   │   ├── ProductAdapter.java
│   │   ├── CartAdapter.java
│   │   └── OrderAdapter.java
│   ├── models/             # Data models
│   │   ├── Product.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── User.java
│   ├── api/                # API related classes
│   │   ├── SupabaseApiService.java
│   │   └── ApiClient.java
│   ├── utils/              # Utility classes
│   │   ├── SharedPrefsManager.java
│   │   └── Utils.java
│   └── MainActivity.java
└── src/main/res/
    ├── layout/             # XML layout files
    ├── drawable/           # Drawable resources
    ├── values/             # Colors, strings, etc.
    └── menu/               # Menu resources
```

## Setup dan Instalasi

1. **Clone Repository**
   ```bash
   git clone <repository-url>
   cd Matchan
   ```

2. **Buka di Android Studio**
   - Buka Android Studio
   - Pilih "Open an existing project"
   - Pilih folder Matchan

3. **Konfigurasi Supabase**
   - Pastikan Supabase project sudah setup
   - Update API key dan base URL di `ApiClient.java` jika diperlukan

4. **Build dan Run**
   - Sync project dengan Gradle files
   - Build dan run aplikasi di emulator atau device

## Cara Penggunaan

1. **Registrasi/Login**
   - Buka aplikasi dan daftar akun baru atau login dengan akun existing

2. **Mengelola Produk**
   - Masuk ke tab "Produk"
   - Tap tombol "+" untuk menambah produk baru
   - Tap tombol edit/delete pada produk untuk mengubah/menghapus

3. **Melakukan Transaksi**
   - Masuk ke tab "Transaksi"
   - Pilih produk dari daftar di sebelah kiri
   - Atur quantity di keranjang
   - Input nama customer dan uang yang diterima
   - Tap "Proses Pesanan"

4. **Melihat Riwayat**
   - Masuk ke tab "Riwayat" untuk melihat semua transaksi

5. **Profile**
   - Masuk ke tab "Profile" untuk melihat info akun dan logout

## Kontribusi

Aplikasi ini dibuat sebagai project pembelajaran. Kontribusi dan saran perbaikan sangat diterima.

## Lisensi

MIT License - Silakan gunakan dan modifikasi sesuai kebutuhan.
