/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;

import java.io.Serializable;

/**
 * Kelas abstrak dasar yang merepresentasikan tiket masuk atau akses wahana
 * pada taman bermain beserta pengelolaan stok dan informasi detail tiket.
 *
 * @author USER
 */
public abstract class Tiket implements Serializable {

    private static final long serialVersionUID = 1L;

    private String kodeTiket;
    private String namaWahana;
    private double hargaDasar;
    private int stok;

    /**
     * Membuat objek dasar tiket dengan validasi kode, nama wahana, harga dasar, dan stok.
     *
     * @param kodeTiket kode unik tiket
     * @param namaWahana nama wahana yang terkait dengan tiket
     * @param hargaDasar harga dasar tiket sebelum biaya tambahan atau aturan kelas
     * @param stok jumlah stok awal tiket yang tersedia
     * @throws IllegalArgumentException jika harga dasar negatif, stok negatif,
     * kode tiket kosong, atau nama wahana kosong
     */
    protected Tiket(String kodeTiket, String namaWahana, double hargaDasar, int stok) {
        if (hargaDasar < 0 || stok < 0) {
            throw new IllegalArgumentException("Harga dasar atau stok tidak boleh bernilai negatif!");
        }
        if (kodeTiket == null || kodeTiket.isBlank()) {
            throw new IllegalArgumentException("Kode tiket wajib diisi.");
        }
        if (namaWahana == null || namaWahana.isBlank()) {
            throw new IllegalArgumentException("Nama wahana wajib diisi.");
        }
        this.kodeTiket = kodeTiket.trim();
        this.namaWahana = namaWahana.trim();
        this.hargaDasar = hargaDasar;
        this.stok = stok;
    }

    /**
     * Mengambil kode unik tiket.
     *
     * @return kode tiket
     */
    public String getKodeTiket() {
        return kodeTiket;
    }

    /**
     * Memperbarui kode tiket jika nilai baru tidak kosong.
     *
     * @param kodeTiket kode tiket baru
     */
    public void setKodeTiket(String kodeTiket) {
        if (kodeTiket != null && !kodeTiket.isBlank()) {
            this.kodeTiket = kodeTiket.trim();
        }
    }

    /**
     * Mengambil nama wahana.
     *
     * @return nama wahana
     */
    public String getNamaWahana() {
        return namaWahana;
    }

    /**
     * Memperbarui nama wahana jika nilai baru tidak kosong.
     *
     * @param namaWahana nama wahana baru
     */
    public void setNamaWahana(String namaWahana) {
        if (namaWahana != null && !namaWahana.isBlank()) {
            this.namaWahana = namaWahana.trim();
        }
    }

    /**
     * Mengambil harga dasar tiket.
     *
     * @return harga dasar tiket
     */
    public double getHargaDasar() {
        return hargaDasar;
    }

    /**
     * Memperbarui harga dasar tiket.
     *
     * @param hargaDasar harga dasar baru
     * @throws IllegalArgumentException jika harga dasar bernilai negatif
     */
    public void setHargaDasar(double hargaDasar) {
        if (hargaDasar < 0) {
            throw new IllegalArgumentException("Harga dasar tidak boleh negatif.");
        }
        this.hargaDasar = hargaDasar;
    }

    /**
     * Mengambil jumlah stok tiket saat ini.
     *
     * @return jumlah stok tersedia
     */
    public int getStok() {
        return stok;
    }

    /**
     * Memperbarui jumlah stok tiket secara langsung.
     *
     * @param stok jumlah stok baru
     * @throws IllegalArgumentException jika stok bernilai negatif
     */
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /**
     * Mengurangi stok tiket sejumlah kuantitas pembelian yang valid.
     *
     * @param jumlah jumlah tiket yang dikurangi dari stok
     * @throws IllegalArgumentException jika jumlah kurang dari atau sama dengan 0
     * atau melebihi stok yang tersedia
     */
    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tiket harus lebih dari 0.");
        }
        if (this.stok < jumlah) {
            throw new IllegalArgumentException("Stok tiket '" + namaWahana + "' tidak mencukupi (tersedia: " + stok + ").");
        }
        this.stok -= jumlah;
    }

    /**
     * Mengambil label tipe tiket.
     *
     * @return nama tipe tiket
     */
    public abstract String getTipeTiket();

    /**
     * Mengambil informasi tambahan spesifik untuk jenis tiket.
     *
     * @return teks keterangan tambahan
     */
    public abstract String getKeteranganTambahan();

    /**
     * Menghitung harga akhir tiket per unit.
     *
     * @return harga tiket setelah perhitungan kelas/biaya tambahan
     */
    public abstract double hitungHargaTiket();

    /**
     * Mengambil teks aturan akses wahana untuk tiket ini.
     *
     * @return teks aturan akses wahana
     */
    public abstract String getAturanAksesTeks();

    /**
     * Mencetak aturan akses wahana ke output standar.
     */
    public void cetakAturanAkses() {
        System.out.println(getAturanAksesTeks());
    }

    /**
     * Menyusun ringkasan informasi tiket dalam satu baris teks.
     *
     * @return ringkasan informasi tiket
     */
    public String getInfoTeks() {
        String statusStok = stok > 0 ? String.valueOf(stok) : "SOLD OUT";
        return String.format("%s | %s | Total: Rp%.0f | %s | Stok: %s",
                kodeTiket, namaWahana, hitungHargaTiket(), getKeteranganTambahan(), statusStok);
    }

    /**
     * Menyusun rincian lengkap informasi tiket termasuk fasilitas atau asuransi bila tersedia.
     *
     * @return rincian lengkap informasi tiket
     */
    public String getDetailLengkap() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tipe Tiket   : ").append(getTipeTiket()).append("\n");
        sb.append("Kode Tiket   : ").append(kodeTiket).append("\n");
        sb.append("Nama Wahana  : ").append(namaWahana).append("\n");
        sb.append("Harga Dasar  : Rp").append(String.format("%.0f", hargaDasar)).append("\n");
        sb.append("Keterangan   : ").append(getKeteranganTambahan()).append("\n");
        sb.append("Harga Satuan : Rp").append(String.format("%.0f", hitungHargaTiket())).append("\n");
        sb.append("Stok Tersedia: ").append(stok > 0 ? stok : "SOLD OUT").append("\n");
        sb.append("Akses Wahana : ").append(getAturanAksesTeks());
        if (this instanceof DapatFasilitas df) {
            sb.append("\n").append(df.infoFasilitasKhusus());
        }
        if (this instanceof DapatAsuransi da) {
            sb.append("\n").append(da.infoAsuransiSingkat());
        }
        return sb.toString();
    }

    /**
     * Menampilkan ringkasan detail tiket ke output standar.
     */
    public void tampilkanDetailTiket() {
        System.out.println(getInfoTeks());
    }

    /**
     * Mengembalikan representasi string dari tiket berdasarkan informasi ringkasnya.
     *
     * @return teks informasi tiket
     */
    @Override
    public String toString() {
        return getInfoTeks();
    }
}