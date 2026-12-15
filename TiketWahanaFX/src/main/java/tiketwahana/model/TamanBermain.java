/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Kelas model utama yang mengelola data tiket wahana, pengunjung,
 * transaksi pembelian, serta persistensi berkas (.dat dan .txt) pada taman bermain.
 */
public class TamanBermain implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String namaTaman;
    private boolean buka;
    private final List<Tiket> daftarTiket = new ArrayList<>();
    private final Map<String, Pengunjung> daftarPengunjung = new LinkedHashMap<>();
    private final List<TransaksiPembelian> riwayatTransaksi = new ArrayList<>();

    /**
     * Membuat instance TamanBermain dengan nama tertentu.
     *
     * @param namaTaman nama taman bermain yang dikelola
     * @throws IllegalArgumentException jika namaTaman bernilai null atau kosong
     */
    public TamanBermain(String namaTaman) {
        if (namaTaman == null || namaTaman.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama taman bermain tidak boleh kosong.");
        }
        this.namaTaman = namaTaman.trim();
        this.buka = false;
    }

    /**
     * Mengambil nama taman bermain.
     *
     * @return nama taman bermain
     */
    public String getNamaTaman() {
        return namaTaman;
    }

    /**
     * Memeriksa apakah operasional taman bermain sedang buka.
     *
     * @return true jika taman sedang buka, false jika tutup
     */
    public boolean isBuka() {
        return buka;
    }

    /**
     * Membuka operasional taman bermain dan mengisi data awal jika masih kosong.
     */
    public void bukaTamanBermain() {
        this.buka = true;
        if (daftarTiket.isEmpty()) {
            try{
            tambahTiket(new TiketReguler("TKT-001", "Bianglala", 50000, 10, 10));
            tambahTiket(new TiketVIP("TKT-002", "Roller Coaster", 120000, 5, true, 30000));
            tambahTiket(new TiketVVIP("TKT-004", "Kora-Kora VVIP", 200000, 3, true, 100000));
            } catch (Exception e) {
                throw new IllegalStateException("Gagal menginisialisasi data tiket awal: " + e.getMessage(), e);
            }
        }
        if (daftarPengunjung.isEmpty()) {
            tambahPengunjung(new Pengunjung("CUST-001", "Budi Santoso"));
        }
    }

    /**
     * Menutup operasional taman bermain.
     */
    public void tutupTamanBermain() {
        this.buka = false;
    }

    /**
     * Menambahkan objek tiket baru setelah memvalidasi keunikan kode tiket.
     *
     * @param tiket objek tiket yang akan ditambahkan
     * @throws IllegalArgumentException jika tiket null atau kode tiket sudah terdaftar
     */
    public void tambahTiket(Tiket tiket) {
        Objects.requireNonNull(tiket, "Objek tiket tidak boleh null.");
        for (Tiket existing : daftarTiket) {
            if (existing.getKodeTiket().equalsIgnoreCase(tiket.getKodeTiket())) {
                throw new IllegalArgumentException("Kode tiket sudah digunakan: " + tiket.getKodeTiket());
            }
        }
        daftarTiket.add(tiket);
    }

    /**
     * Menghapus tiket berdasarkan kode tiket.
     *
     * @param kodeTiket kode tiket yang ingin dihapus
     * @return true jika tiket berhasil dihapus dari daftar
     * @throws TiketTidakDitemukanException jika tiket dengan kode tersebut tidak ditemukan
     */
    public boolean hapusTiketByKode(String kodeTiket) throws TiketTidakDitemukanException {
        Tiket target = cariTiketByKode(kodeTiket);
        return daftarTiket.remove(target);
    }

    /**
     * Mencari tiket berdasarkan kode tiket.
     *
     * @param kodeTiket kode tiket yang dicari
     * @return objek Tiket yang sesuai dengan kode
     * @throws TiketTidakDitemukanException jika kode kosong atau tiket tidak ditemukan
     */
    public Tiket cariTiketByKode(String kodeTiket) throws TiketTidakDitemukanException {
        if (kodeTiket == null || kodeTiket.trim().isEmpty()) {
            throw new TiketTidakDitemukanException("Kode tiket tidak boleh kosong.");
        }
        String target = kodeTiket.trim();
        for (Tiket tiket : daftarTiket) {
            if (tiket.getKodeTiket().equalsIgnoreCase(target)) {
                return tiket;
            }
        }
        throw new TiketTidakDitemukanException("Tiket dengan kode '" + target + "' tidak ditemukan.");
    }

    /**
     * Mengambil tiket berdasarkan indeks pada daftar tiket.
     *
     * @param index posisi indeks tiket pada daftar
     * @return objek Tiket pada indeks yang diminta
     * @throws IndexOutOfBoundsException jika indeks berada di luar batas daftar
     */
    public Tiket getTiketInt(int index) {
        return daftarTiket.get(index);
    }

    /**
     * Mengembalikan daftar tiket yang tidak dapat dimodifikasi dari luar kelas.
     *
     * @return daftar tiket bersifat unmodifiable
     */
    public List<Tiket> getDaftarTiket() {
        return Collections.unmodifiableList(daftarTiket);
    }

    /**
     * Mendaftarkan data pengunjung baru ke dalam sistem.
     *
     * @param pengunjung objek pengunjung yang akan didaftarkan
     * @throws IllegalArgumentException jika pengunjung null atau ID pengunjung kosong
     */
    public void tambahPengunjung(Pengunjung pengunjung) {
        Objects.requireNonNull(pengunjung, "Objek pengunjung tidak boleh null.");
        if (pengunjung.getIdPengunjung() == null || pengunjung.getIdPengunjung().trim().isEmpty()) {
            throw new IllegalArgumentException("ID pengunjung tidak boleh kosong.");
        }
        daftarPengunjung.put(pengunjung.getIdPengunjung().trim(), pengunjung);
    }

    /**
     * Mengambil data pengunjung berdasarkan ID pengunjung.
     *
     * @param idPengunjung ID unik pengunjung
     * @return objek Pengunjung jika ditemukan, atau null jika tidak ada
     */
    public Pengunjung getPengunjung(String idPengunjung) {
        if (idPengunjung == null) {
            return null;
        }
        return daftarPengunjung.get(idPengunjung.trim());
    }

    /**
     * Mengembalikan daftar pengunjung yang tidak dapat dimodifikasi dari luar kelas.
     *
     * @return daftar pengunjung bersifat unmodifiable
     */
    public List<Pengunjung> getDaftarPengunjung() {
        return Collections.unmodifiableList(new ArrayList<>(daftarPengunjung.values()));
    }

    /**
     * Mencatat transaksi pembelian tiket dan mengurangi stok tiket.
     *
     * @param pengunjung pengunjung yang melakukan pembelian
     * @param tiket tiket yang dibeli
     * @param jumlah kuantitas tiket yang dibeli
     * @return objek TransaksiPembelian yang baru tercatat
     * @throws IllegalArgumentException jika jumlah kurang dari/sama dengan 0 atau stok tidak mencukupi
     */
    public TransaksiPembelian catatTransaksi(Pengunjung pengunjung, Tiket tiket, int jumlah) {
        Objects.requireNonNull(pengunjung, "Data pengunjung wajib dipilih.");
        Objects.requireNonNull(tiket, "Data tiket wajib dipilih.");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian tiket harus lebih dari 0.");
        }
        if (tiket.getStok() < jumlah) {
            throw new IllegalArgumentException("Stok tiket tidak mencukupi. Tersedia: " + tiket.getStok());
        }
        tiket.kurangiStok(jumlah);
        TransaksiPembelian transaksi = new TransaksiPembelian(pengunjung, tiket, jumlah);
        riwayatTransaksi.add(transaksi);
        return transaksi;
    }

    /**
     * Mengembalikan riwayat transaksi yang tidak dapat dimodifikasi dari luar kelas.
     *
     * @return daftar transaksi bersifat unmodifiable
     */
    public List<TransaksiPembelian> getRiwayatTransaksi() {
        return Collections.unmodifiableList(riwayatTransaksi);
    }

    /**
     * Menyimpan seluruh objek TamanBermain ke berkas biner (.dat).
     *
     * @param namaFile path atau nama berkas tujuan (.dat)
     * @throws IOException jika nama berkas kosong atau terjadi kesalahan saat menulis berkas
     */
    public void simpanDataKeFile(String namaFile) throws IOException {
        if (namaFile == null || namaFile.trim().isEmpty()) {
            throw new IOException("Nama berkas .dat tidak boleh kosong.");
        }
        Path path = Paths.get(namaFile.trim());
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
            oos.writeObject(this);
        }
    }

    /**
     * Memuat objek TamanBermain dari berkas biner (.dat).
     *
     * @param namaFile path atau nama berkas sumber (.dat)
     * @return instance TamanBermain hasil deserialisasi
     * @throws IOException jika berkas gagal dibaca atau format objek tidak valid
     * @throws ClassNotFoundException jika definisi kelas hasil serialisasi tidak ditemukan
     */
    public static TamanBermain muatDataDariFile(String namaFile) throws IOException, ClassNotFoundException {
        if (namaFile == null || namaFile.trim().isEmpty()) {
            throw new IOException("Nama berkas .dat tidak boleh kosong.");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(namaFile.trim()))) {
            Object obj = ois.readObject();
            if (!(obj instanceof TamanBermain)) {
                throw new IOException("Isi berkas bukan objek TamanBermain yang valid.");
            }
            return (TamanBermain) obj;
        }
    }

    /**
     * Menambahkan satu baris log transaksi ke berkas teks (.txt).
     *
     * @param namaFileLog path atau nama berkas log (.txt)
     * @param barisLog teks ringkasan transaksi yang akan dicatat
     * @throws IOException jika nama berkas kosong atau terjadi kesalahan penulisan berkas
     */
    public void tulisLogTransaksi(String namaFileLog, String barisLog) throws IOException {
        if (namaFileLog == null || namaFileLog.trim().isEmpty()) {
            throw new IOException("Nama berkas log .txt tidak boleh kosong.");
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
            writer.write(barisLog == null ? "" : barisLog);
            writer.newLine();
        }
    }

    /**
     * Membaca seluruh baris catatan log transaksi dari berkas teks (.txt).
     *
     * @param namaFileLog path atau nama berkas log (.txt)
     * @return daftar baris log transaksi
     * @throws IOException jika nama berkas kosong atau berkas gagal dibaca
     */
    public List<String> bacaLogTransaksi(String namaFileLog) throws IOException {
        List<String> lines = new ArrayList<>();
        if (namaFileLog == null || namaFileLog.trim().isEmpty()) {
            throw new IOException("Nama berkas log .txt tidak boleh kosong.");
        }
        Path path = Paths.get(namaFileLog.trim());
        if (!Files.exists(path)) {
            return lines;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }
}