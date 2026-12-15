/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;

import tiketwahana.model.Tiket;
import tiketwahana.model.DapatFasilitas;
import tiketwahana.model.DapatAsuransi;

/**
 *
 * @author USER
 */
public class TiketVVIP extends Tiket implements DapatFasilitas, DapatAsuransi {
    private static final long serialVersionUID = 1L;

    private boolean aksesLounge;
    private double biayaSouvenir;

    public TiketVVIP(String kodeTiket, String namaWahana, double hargaDasar, int stok,
                     boolean aksesLounge, double biayaSouvenir) throws Exception {
        super(kodeTiket, namaWahana, hargaDasar, stok);
        if (biayaSouvenir < 0) {
            throw new IllegalArgumentException("Biaya souvenir tidak boleh negatif.");
        }
        this.aksesLounge = aksesLounge;
        this.biayaSouvenir = biayaSouvenir;
    }

    public boolean isAksesLounge() {
        return aksesLounge;
    }

    public double getBiayaSouvenir() {
        return biayaSouvenir;
    }

    @Override
    public String getTipeTiket() {
        return "VVIP";
    }

    @Override
    public String getKeteranganTambahan() {
        String lounge = aksesLounge ? "Ya" : "Tidak";
        return String.format("Lounge:%s, Souvenir:Rp%.0f", lounge, biayaSouvenir);
    }

    @Override
    public double hitungHargaTiket() {
        return getHargaDasar() + biayaSouvenir;
    }

    @Override
    public String getAturanAksesTeks() {
        return "[Tiket VVIP] Akses Jalur VIP Prioritas Tertinggi + Merchandise Eksklusif!";
    }

    @Override
    public String infoFasilitasKhusus() {
        return "-> [Fasilitas Khusus] Akses prioritas naik sepuasnya tanpa antre & Merchandise Eksklusif.";
    }

    @Override
    public void tampilkanFasilitasKhusus() {
        System.out.println(infoFasilitasKhusus());
    }

    @Override
    public String infoAsuransiSingkat() {
        return "-> [Asuransi VVIP] Perlindungan kecelakaan penuh senilai Rp20.000.000 selama bermain.";
    }

    @Override
    public void tampilkanInfoAsuransi() {
        System.out.println(infoAsuransiSingkat());
    }
}