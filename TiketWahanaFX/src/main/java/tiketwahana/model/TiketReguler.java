/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;

import tiketwahana.model.Tiket;

/**
 *
 * @author USER
 */

public class TiketReguler extends Tiket {
    private static final long serialVersionUID = 1L;

    private double diskonHariKerja;

    public TiketReguler(String kodeTiket, String namaWahana, double hargaDasar, int stok, double diskonHariKerja)
            throws Exception {
        super(kodeTiket, namaWahana, hargaDasar, stok);
        setDiskonHariKerja(diskonHariKerja);
    }

    public double getDiskonHariKerja() {
        return diskonHariKerja;
    }

    public void setDiskonHariKerja(double diskonHariKerja) {
        if (diskonHariKerja < 0 || diskonHariKerja > 100) {
            throw new IllegalArgumentException("Diskon hari kerja harus di antara 0 sampai 100%.");
        }
        this.diskonHariKerja = diskonHariKerja;
    }

    @Override
    public String getTipeTiket() {
        return "Reguler";
    }

    @Override
    public String getKeteranganTambahan() {
        return String.format("Diskon: %.0f%%", diskonHariKerja);
    }

    @Override
    public double hitungHargaTiket() {
        double potongan = getHargaDasar() * (diskonHariKerja / 100.0);
        return getHargaDasar() - potongan;
    }

    @Override
    public String getAturanAksesTeks() {
        return "[Tiket Reguler] Akses jalur antrean reguler (potongan hari kerja " + String.format("%.0f%%", diskonHariKerja) + ").";
    }

    @Override
    public String getInfoTeks() {
        String statusStok = getStok() > 0 ? String.valueOf(getStok()) : "SOLD OUT";
        return String.format("%s | %s | Total: Rp%.0f | Diskon: %.0f%% | Stok: %s",
                getKodeTiket(), getNamaWahana(), hitungHargaTiket(), diskonHariKerja, statusStok);
    }
}