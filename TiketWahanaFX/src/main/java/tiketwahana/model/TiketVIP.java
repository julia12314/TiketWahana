/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;

import tiketwahana.model.Tiket;
import tiketwahana.model.DapatFasilitas;

/**
 *
 * @author USER
 */
public class TiketVIP extends Tiket implements DapatAsuransi {
    private static final long serialVersionUID = 1L;

    private boolean aksesFastTrack;
    private double biayaFasilitasVIP;

    public TiketVIP(String kodeTiket, String namaWahana, double hargaDasar, int stok,
                    boolean aksesFastTrack, double biayaFasilitasVIP) throws Exception {
        super(kodeTiket, namaWahana, hargaDasar, stok);
        if (biayaFasilitasVIP < 0) {
            throw new IllegalArgumentException("Biaya fasilitas VIP tidak boleh negatif.");
        }
        this.aksesFastTrack = aksesFastTrack;
        this.biayaFasilitasVIP = biayaFasilitasVIP;
    }

    public boolean isAksesFastTrack() {
        return aksesFastTrack;
    }

    public double getBiayaFasilitasVIP() {
        return biayaFasilitasVIP;
    }

    @Override
    public String getTipeTiket() {
        return "VIP";
    }

    @Override
    public String getKeteranganTambahan() {
        String ft = aksesFastTrack ? "Ya" : "Tidak";
        return String.format("FT:%s, VIP:Rp%.0f", ft, biayaFasilitasVIP);
    }

    @Override
    public double hitungHargaTiket() {
        return getHargaDasar() + biayaFasilitasVIP;
    }

    @Override
    public String getAturanAksesTeks() {
        return aksesFastTrack
                ? "[Tiket VIP] Akses jalur cepat (Fast Track) dan prioritas antrean."
                : "[Tiket VIP] Akses fasilitas VIP tanpa Fast Track.";
    }

    @Override
    public String infoAsuransiSingkat() {
        return "-> [Asuransi VIP] Perlindungan dasar pengunjung wahana VIP.";
    }

    @Override
    public void tampilkanInfoAsuransi() {
        System.out.println(infoAsuransiSingkat());
    }
}