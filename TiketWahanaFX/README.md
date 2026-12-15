# TiketWahanaFX — Sistem Loket & Manajemen Tiket Taman Bermain (Taman Ceria)

Aplikasi desktop berbasis **JavaFX (Maven)** untuk pengelolaan data tiket wahana, pengunjung, transaksi pembelian, penyimpanan data serialisasi, serta pencatatan log transaksi pada sistem loket **Taman Ceria**.

---

## Struktur Paket & Arsitektur MVC

Proyek menerapkan pemisahan arsitektur **Model–View–Controller (MVC)**:

- `tiketwahana`
  - `Launcher.java` — Titik masuk (*entry point*) aplikasi JavaFX.
  - `TiketWahana.java` — Kelas utama JavaFX (`Application`) yang mengatur perpindahan *scene* (Login & Dashboard) serta inisialisasi model.
- `tiketwahana.model`
  - `TamanBermain.java` — Model utama pengelola daftar tiket, daftar pengunjung, riwayat transaksi, validasi bisnis, serialisasi `.dat`, dan pembacaan/penulisan log `.txt`.
  - `Tiket.java`, `TiketReguler.java`, `TiketVIP.java`, `TiketVVIP.java` — Hierarki kelas tiket berbasis pewarisan (*inheritance*), polimorfisme perhitungan harga, dan antarmuka fasilitas/asuransi (`DapatFasilitas`, `DapatAsuransi`, `ZonaWahana`).
  - `Pengunjung.java` — Representasi data pengunjung taman bermain.
  - `TransaksiPembelian.java` — Pencatatan transaksi pembelian tiket dan pembaruan stok.
  - `TiketTidakDitemukanException.java` — *Custom checked exception* ketika kode tiket tidak ditemukan.
- `tiketwahana.view`
  - `DialogHelper.java` — Utilitas tampilan dialog peringatan/informasi JavaFX.
- `tiketwahana.controller`
  - `LoginController.java` — Controller halaman autentikasi petugas loket.
  - `DashboardController.java` — Controller halaman utama dashboard (CRUD tiket, pencarian langsung, proses transaksi, simpan/muat data, dan tampilan log).
- `src/main/resources`
  - `LoginView.fxml`, `DashboardView.fxml` — Desain antarmuka FXML.
- `tiketwahana.test`
  - `ModelTest.java` — Pengujian unit otomatis menggunakan **JUnit 5**.

---

## Fitur Utama

1. **Autentikasi Petugas Loket** melalui halaman Login sebelum masuk ke Dashboard.
2. **Manajemen Tiket Wahana** (Tambah tiket Reguler/VIP/VVIP, hapus tiket, serta pencarian langsung berdasarkan kode atau nama wahana).
3. **Transaksi Pembelian Tiket** dengan validasi input, pengurangan stok otomatis, dan perhitungan total bayar.
4. **Persistensi Data & Log Transaksi**:
   - Simpan dan muat state objek `TamanBermain` ke berkas biner `data_taman_ceria.dat`.
   - Pencatatan riwayat transaksi secara otomatis ke berkas teks `log_transaksi_taman_ceria.txt` menggunakan `try-with-resources`.
5. **Enkapsulasi & Penanganan Exception**:
   - Koleksi internal diekspos menggunakan `Collections.unmodifiableList(...)`.
   - Penanganan *checked* dan *unchecked exception* di lapisan model maupun antarmuka pengguna.

---

## Cara Kompilasi, Menjalankan Aplikasi, dan Pengujian

### 1. Build Proyek (Maven)
Melalui NetBeans: klik menu **Run $\rightarrow$ Clean and Build Project**, atau melalui terminal:
```bash
mvn clean compile
