# Aplikasi Pengaduan Masyarakat

Aplikasi desktop berbasis **Java Swing** dan **MySQL** untuk mengelola pengaduan masyarakat. Masyarakat dapat mengirim laporan beserta foto, sedangkan petugas dapat melihat laporan, memberi tanggapan, dan memperbarui status penanganan.

Project ini dibuat di **NetBeans**

## Fitur

**Umum**
- Login sebagai Masyarakat atau Petugas
- Pendaftaran akun masyarakat baru

**Masyarakat**
- Membuat pengaduan (isi laporan dan foto opsional)
- Melihat riwayat pengaduan beserta statusnya
- Melihat tanggapan dari petugas
- Menghapus pengaduan yang masih berstatus *Menunggu*

**Petugas**
- Melihat seluruh pengaduan dengan filter status
- Ringkasan jumlah pengaduan (Total, Menunggu, Diproses, Selesai)
- Memberi tanggapan sekaligus mengubah status menjadi *Diproses* atau *Selesai*
- Mengelola data masyarakat (tambah, ubah, hapus, cari berdasarkan NIK)

## Teknologi

- Java (Swing) dengan JDK 8 atau lebih baru
- MySQL / MariaDB (XAMPP)
- MySQL Connector/J (sudah disertakan di folder `lib`)
- NetBeans IDE (Ant)

## Struktur Project

```
MASYARAKAT_2410010127
├── database/
│   └── masyarakat_2410010127.sql
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── nbproject/
├── src/
│   ├── crud/
│   │   └── crud.java
│   ├── frame/
│   │   ├── frameLogin.java
│   │   ├── frameBerandaMasyarakat.java
│   │   ├── frameBerandaPetugas.java
│   │   └── frameMasyarakat.java
│   └── praktekpbo/
│       └── Praktekpbo.java
├── build.xml
└── manifest.mf
```

## Struktur Database

Nama database: `db_pengaduan_masyarakat`

| Tabel | Kolom utama |
|---|---|
| `masyarakat` | nik, nama, username, password, telp, foto_profile |
| `petugas` | id_petugas, nama_petugas, username, password, telp, jabatan, foto_profile |
| `pengaduan` | id_pengaduan, tgl_pengaduan, nik, isi_laporan, foto, status |
| `tanggapan` | id_tanggapan, id_pengaduan, tgl_tanggapan, tanggapan, id_petugas |

## Cara Menjalankan

1. **Siapkan database**
   - Jalankan Apache dan MySQL di XAMPP.
   - Buka `http://localhost/phpmyadmin`, pilih **Import**, lalu pilih file `database/masyarakat_2410010127.sql`.
2. **Buka project di NetBeans**
   - Pilih **File → Open Project**, lalu pilih folder project.
   - Jika muncul masalah platform, klik kanan project → **Properties → Libraries**, lalu pilih JDK yang terpasang.
3. **Jalankan**
   - Klik kanan project → **Clean and Build**, lalu **Run** (F6).
   - Class utama: `praktekpbo.Praktekpbo`.

Koneksi database dapat disesuaikan di `src/crud/crud.java` (default: user `root`, password kosong, port `3306`).

## Akun Contoh

| Peran | Username | Password |
|---|---|---|
| Masyarakat | `budi` | `password` |
| Petugas | `petugas` | `password` |

## Alur Penggunaan

1. Masyarakat login (atau mendaftar), lalu mengirim pengaduan.
2. Petugas login, memilih pengaduan, menulis tanggapan, dan mengubah status.
3. Masyarakat melihat tanggapan dan status terbaru di tab **Riwayat & Tanggapan**.

## Catatan

- Foto pengaduan disimpan di folder `foto_pengaduan` yang dibuat otomatis oleh aplikasi.
- Password pada versi ini masih disimpan apa adanya (belum di-hash), sehingga belum cocok untuk penggunaan nyata.

## Pembuat

- Nama  : Ahmad Zaini
- NPM   : 2410010127
- Kelas : 5E