# WashTrack v3 - Sistem Informasi Laundry

Aplikasi desktop Java Swing + MySQL (JDBC) untuk tugas PBO (OOP, Interface/Abstract, GUI, Thread).

## Cara menjalankan
1. Nyalakan **MySQL** di XAMPP (user `root`, tanpa password, port 3306).
2. Import database: buka phpMyAdmin -> Import -> pilih `database/washtrack.sql`
   (atau: `mysql -uroot < database/washtrack.sql`). Script ini membuat ulang database `washtrack` beserta data contoh.
3. Jalankan:
   - **VS Code**: buka folder ini, tekan Run (`.vscode/launch.json` sudah disiapkan), atau
   - **Terminal** (Linux/Mac): `java -cp "bin:lib/mysql-connector-j-8.0.33.jar" washtrack.Main`
   - **Terminal** (Windows): `java -cp "bin;lib/mysql-connector-j-8.0.33.jar" washtrack.Main`
4. Compile ulang bila kode diubah (ikon PNG ikut disalin ke `bin`):
   `javac -cp lib/mysql-connector-j-8.0.33.jar -d bin $(find src -name "*.java")` lalu `cp -r src/assets bin/assets`
   (Windows: `xcopy src\assets bin\assets /E /I`)

Login admin: `admin` / `admin123`. Pelanggan tidak perlu login (Mode Pelanggan).
Tanpa MySQL aplikasi tetap jalan dalam mode Offline (data hanya di memori).

## Struktur
- `src/washtrack/model` : User (abstract), Admin, Pelanggan, PesananLaundry, ManajerPesanan, StatusCucian
- `src/washtrack/service` : LayananLaundry (abstract) + 4 layanan, interface Pembayaran + 3 metode, ProgressListener
- `src/washtrack/worker` : MesinLaundryPool (3 mesin, thread pool + prioritas Express), ProsesCucianWorker (proses tahap), PelacakEstimasi (sisa waktu), PenyiarGui (invokeLater ke GUI)
- `src/washtrack/db` : DatabaseConnection, PesananDAO (JDBC)
- `src/washtrack/gui` : seluruh tampilan Swing
- `src/assets/icons` : ikon PNG (logo, kasir, mesin, pelanggan, riwayat, dll.), dimuat dari classpath

## Penerapan materi PBO
| Materi | Di mana |
|---|---|
| Encapsulation | field private + getter/setter ber-validasi (Pelanggan, PesananLaundry) |
| Inheritance | `Pelanggan` dan `Admin` mewarisi `User` |
| Abstract class | `User`, `LayananLaundry` |
| Polymorphism | `hitungBiaya()` di-override per layanan; `getPeran()` / `bolehKelolaTransaksi()` per User; `Pembayaran` per metode |
| Interface | `Pembayaran` (QRIS, Transfer Bank, Tunai), `Trackable`, `ProgressListener` |
| GUI | Java Swing (CardLayout, JTable, JProgressBar, SwingWorker) |
| Thread | `ThreadPoolExecutor` 3 mesin + `PriorityBlockingQueue`; proses DB dari GUI memakai `SwingWorker` |
| JDBC | MySQL: pelanggan, layanan, pesanan_laundry, riwayat_status |

## Aturan harga (polimorfisme)
- Reguler: berat x Rp 7.000
- Express: berat x Rp 12.000 + biaya prioritas Rp 5.000 (masuk antrean lebih dulu)
- Cuci Kering Hemat: berat x Rp 5.000, diskon 10% jika >= 5 kg
- Setrika Saja: berat x Rp 4.000, minimal ditagih 1 kg

## Perubahan dari versi sebelumnya
- Tambah `User`/`Admin`, `Pelanggan extends User`, interface `Pembayaran`, override `hitungBiaya`.
- Pelanggan dengan No. HP sama tidak lagi dibuat ganda (+ `UNIQUE` pada `no_hp`).
- Gagal simpan ke database sekarang menampilkan pesan error (tidak pura-pura sukses).
- Operasi database dari tombol GUI berjalan di thread terpisah.
- Kode akses pelanggan sekarang acak (WT + 4 angka), tidak lagi dari nomor HP.
- v3: ikon PNG di tab, kartu ringkasan, kartu mesin, dan logo.
- Tampilan baru: ringkasan di Kasir, 3 kartu mesin + waiting list, tab Pelanggan, tabel riwayat tidak terpotong.
- Perbaikan bug: pesanan yang tidak sempat jalan tidak lagi mengurangi hitungan mesin aktif.

## Keterbatasan yang diketahui
- Nomor nota (`WT-xxx`) dihitung di memori; jangan jalankan dua aplikasi sekaligus pada satu database.
- Data awal dimuat dari database saat aplikasi mulai (sekitar 1 detik).
- Pencarian Riwayat Pesanan di Mode Pelanggan memakai No. HP saja.
- Akun admin tertanam di kode (cukup untuk tugas, bukan untuk produksi).
