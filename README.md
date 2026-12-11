# ☕ AMORETTE
### Sistem Manajemen Kafe Sederhana

**AMORETTE** merupakan aplikasi desktop sederhana berbasis Java yang dirancang untuk membantu pengelolaan operasional dasar sebuah kafe, mulai dari pengelolaan menu, pemesanan, hingga pengaturan antrean pesanan.

Proyek ini dikembangkan sebagai bagian dari tugas mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan menerapkan konsep-konsep dasar PBO melalui aplikasi yang sederhana, fungsional, dan mudah digunakan.

---

## ✨ Fitur Utama

AMORETTE memiliki tiga fitur utama:

- **Manajemen Menu** — Menampilkan, menambahkan, dan menghapus daftar menu makanan dan minuman.
- **Manajemen Pesanan** — Memilih menu, menentukan jumlah pesanan, dan menghitung total harga secara otomatis.
- **Antrean Pesanan** — Menampilkan daftar pesanan yang masuk serta memperbarui status pesanan.

### Status Pesanan

Setiap pesanan memiliki salah satu dari tiga status berikut:

- Pending (Menunggu)
- Preparing (Sedang Diproses)
- Completed (Selesai)

---

## 🛠️ Teknologi yang Digunakan

Aplikasi ini dikembangkan menggunakan beberapa teknologi berikut:

- **Java** — Bahasa pemrograman utama.
- **Java Swing** — Pembuatan antarmuka grafis (GUI).
- **MySQL** — Sistem manajemen basis data.
- **JDBC** — Penghubung antara aplikasi Java dan database MySQL.

---

## 📚 Penerapan Konsep PBO

Proyek ini menerapkan tujuh materi utama yang dipelajari dalam mata kuliah Pemrograman Berorientasi Objek:

| Materi | Penerapan |
|---|---|
| Inheritance | Class `Drink` dan `Food` mewarisi class `MenuItem`. |
| Polymorphism | Penggunaan method overriding pada class menu yang berbeda. |
| Abstraction | `MenuItem` digunakan sebagai abstract class. |
| Interface | Interface `Orderable` digunakan untuk mengatur perhitungan pesanan. |
| GUI | Menggunakan komponen Java Swing untuk antarmuka aplikasi. |
| Multithreading | Pemrosesan data antrean pesanan di latar belakang. |
| JDBC | Menghubungkan aplikasi Java dengan database MySQL. |

---

## 📁 Struktur Proyek

Proyek AMORETTE disusun menggunakan beberapa package untuk memisahkan fungsi setiap bagian program agar lebih terorganisasi.

```text
AMORETTE/
│
├── src/
│   ├── model/
│   │   ├── MenuItem.java
│   │   ├── Drink.java
│   │   └── Food.java
│   │
│   ├── database/
│   │   └── DBConnection.java
│   │
│   ├── dao/
│   │   ├── MenuDAO.java
│   │   └── OrderDAO.java
│   │
│   ├── view/
│   │   ├── MainFrame.java
│   │   ├── MenuPanel.java
│   │   └── OrderPanel.java
│   │
│   ├── service/
│   │   └── CafeService.java
│   │
│   ├── worker/
│   │   └── OrderQueueWorker.java
│   │
│   └── Main.java
│
├── database/
│   └── amorette.sql
│
└── README.md
```

---

## 🗄️ Database

AMORETTE menggunakan MySQL dengan dua tabel utama:

### 1. Tabel `menu_items`

Digunakan untuk menyimpan informasi menu makanan dan minuman.

| Kolom | Keterangan |
|---|---|
| id | ID menu |
| name | Nama menu |
| category | Kategori menu |
| price | Harga menu |

### 2. Tabel `orders`

Digunakan untuk menyimpan informasi pesanan pelanggan.

| Kolom | Keterangan |
|---|---|
| id | ID pesanan |
| menu_id | ID menu yang dipesan |
| quantity | Jumlah pesanan |
| total | Total harga |
| status | Status pesanan |

---

## 🚀 Cara Menjalankan Aplikasi

### Persiapan

Sebelum menjalankan aplikasi, pastikan perangkat telah memiliki:

- Java Development Kit (JDK).
- MySQL Server.
- IDE Java (IntelliJ IDEA, NetBeans, atau Eclipse).
- MySQL JDBC Driver.

### Langkah Instalasi

1. Salin repository ke perangkat menggunakan perintah:

   ```bash
   git clone <url-repository>
   ```

2. Buka proyek menggunakan IDE Java.

3. Buat database MySQL untuk AMORETTE.

4. Impor file SQL yang tersedia di dalam folder `database`.

5. Sesuaikan konfigurasi koneksi database pada file `DBConnection.java`.

6. Jalankan file `Main.java` untuk memulai aplikasi.

---

## 🎨 Konsep Desain

AMORETTE mengusung konsep visual kafe yang hangat, nyaman, dan minimalis.

Antarmuka aplikasi dirancang agar sederhana, mudah dipahami, dan nyaman digunakan dengan kombinasi warna:

- Warm Cream
- Soft Brown
- Dusty Pink

---

## 🎓 Informasi Proyek

| Keterangan | Detail |
|---|---|
| Nama Proyek | AMORETTE |
| Jenis Aplikasi | Aplikasi Desktop |
| Mata Kuliah | Pemrograman Berorientasi Objek |
| Bahasa Pemrograman | Java |
| Database | MySQL |
| GUI | Java Swing |

---

*Dibuat dengan ☕ dan Java.*
