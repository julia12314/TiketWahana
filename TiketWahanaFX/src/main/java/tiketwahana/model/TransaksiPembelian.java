/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Merepresentasikan transaksi pembelian tiket wahana oleh pengunjung
 * beserta perhitungan total bayar dan pencatatan log transaksi.
 *
 * @author USER
 */
public class TransaksiPembelian implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Pengunjung pengunjung;
    private final Tiket tiket;
    private final int jumlahBeli;
    private final double totalBayar;
    private final LocalDateTime waktuTransaksi;

    /**
     * Membuat objek transaksi pembelian tiket dengan validasi data dan jumlah beli.
     *
     * @param pengunjung pengunjung yang melakukan pembelian
     * @param tiket tiket wahana yang dibeli
     * @param jumlahBeli jumlah tiket yang dibeli
     * @throws IllegalArgumentException jika pengunjung null, tiket null, atau jumlahBeli kurang dari atau sama dengan 0
     */
    public TransaksiPembelian(Pengunjung pengunjung, Tiket tiket, int jumlahBeli) {
        if (pengunjung == null) {
            throw new IllegalArgumentException("Data pengunjung pembeli tidak boleh kosong.");
        }
        if (tiket == null) {
            throw new IllegalArgumentException("Data tiket tidak boleh kosong.");
        }
        if (jumlahBeli <= 0) {
            throw new IllegalArgumentException("Jumlah tiket yang dibeli minimal 1.");
        }

        this.pengunjung = pengunjung;
        this.tiket = tiket;
        this.jumlahBeli = jumlahBeli;
        this.totalBayar = tiket.hitungHargaTiket() * jumlahBeli;
        this.waktuTransaksi = LocalDateTime.now();
    }

    /**
     * Mengambil data pengunjung pada transaksi ini.
     *
     * @return objek Pengunjung
     */
    public Pengunjung getPengunjung() {
        return pengunjung;
    }

    /**
     * Mengambil data tiket yang dibeli pada transaksi ini.
     *
     * @return objek Tiket
     */
    public Tiket getTiket() {
        return tiket;
    }

    /**
     * Mengambil jumlah tiket yang dibeli.
     *
     * @return jumlah tiket
     */
    public int getJumlahBeli() {
        return jumlahBeli;
    }

    /**
     * Mengambil total pembayaran transaksi.
     *
     * @return total bayar dalam rupiah
     */
    public double getTotalBayar() {
        return totalBayar;
    }

    /**
     * Mengambil waktu terjadinya transaksi.
     *
     * @return waktu transaksi
     */
    public LocalDateTime getWaktuTransaksi() {
        return waktuTransaksi;
    }

    /**
     * Memformat detail transaksi menjadi satu baris teks log.
     *
     * @return baris log transaksi
     */
    public String formatBarisLog() {
        return String.format("Pembeli: %s (%s) | Tiket: %s | Qty: %d | Total: Rp%.0f | Waktu: %s",
                pengunjung.getNama(),
                pengunjung.getIdPengunjung(),
                tiket.getNamaWahana(),
                jumlahBeli,
                totalBayar,
                waktuTransaksi.format(FORMAT_WAKTU));
    }

    /**
     * Menuliskan satu baris log transaksi ke berkas teks.
     *
     * @param namaFileLog path atau nama berkas log tujuan
     * @throws IOException jika nama berkas kosong atau terjadi kesalahan saat menulis berkas
     */
    public void tulisKeLogFile(String namaFileLog) throws IOException {
        if (namaFileLog == null || namaFileLog.trim().isEmpty()) {
            throw new IOException("Nama berkas log tidak boleh kosong.");
        }
        Path path = Paths.get(namaFileLog.trim());
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(formatBarisLog());
            writer.newLine();
        }
    }

    /**
     * Memproses pembelian tiket secara langsung, mengurangi stok, menyimpan log,
     * dan menampilkan struk transaksi ke output standar.
     *
     * @param pengunjung pengunjung pembeli
     * @param tiket tiket yang dibeli
     * @param jumlahBeli jumlah tiket yang dibeli
     * @param namaFileLog path atau nama berkas log transaksi
     * @throws IOException jika penulisan log gagal
     * @throws IllegalArgumentException jika data tidak valid atau stok tidak mencukupi
     */
    public static void prosesBeli(Pengunjung pengunjung, Tiket tiket, int jumlahBeli, String namaFileLog)
            throws IOException {
        TransaksiPembelian transaksi = new TransaksiPembelian(pengunjung, tiket, jumlahBeli);
        tiket.kurangiStok(jumlahBeli);
        transaksi.tulisKeLogFile(namaFileLog);
        System.out.println("\n--- STRUK TRANSAKSI PEMBELIAN ---");
        System.out.println("Pembeli  : " + pengunjung.getNama() + " (" + pengunjung.getIdPengunjung() + ")");
        System.out.println("Tiket    : " + tiket.getNamaWahana() + " (" + tiket.getKodeTiket() + ")");
        System.out.println("Jumlah   : " + jumlahBeli + " tiket");
        System.out.println("Total Rp : Rp" + String.format("%.0f", transaksi.getTotalBayar()));
        System.out.println("Status   : Pembelian Berhasil dicatat di sistem.");
        tiket.cetakAturanAkses();
    }

    /**
     * Mengembalikan representasi string transaksi berdasarkan baris log-nya.
     *
     * @return teks ringkasan transaksi
     */
    @Override
    public String toString() {
        return formatBarisLog();
    }
}