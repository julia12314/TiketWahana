/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.test;

import org.junit.jupiter.api.Test;
import tiketwahana.model.Pengunjung;
import tiketwahana.model.TamanBermain;
import tiketwahana.model.Tiket;
import tiketwahana.model.TiketReguler;
import tiketwahana.model.TiketTidakDitemukanException;
import tiketwahana.model.TiketVIP;
import tiketwahana.model.TiketVVIP;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void testPerhitunganHargaRegulerVipDanVvip() throws Exception {
        Tiket reguler = new TiketReguler("TKT-001", "Bianglala", 50000, 10, 10);
        Tiket vip = new TiketVIP("TKT-002", "Roller Coaster", 120000, 5, true, 30000);
        Tiket vvip = new TiketVVIP("TKT-004", "Kora-Kora VVIP", 200000, 3, true, 100000);

        assertEquals(45000.0, reguler.hitungHargaTiket());
        assertEquals(150000.0, vip.hitungHargaTiket());
        assertEquals(300000.0, vvip.hitungHargaTiket());
    }

    @Test
    void testCariTiketTidakDitemukanMelemparException() {
        TamanBermain taman = new TamanBermain("Taman Ceria");
        taman.bukaTamanBermain();

        assertThrows(TiketTidakDitemukanException.class, () -> taman.cariTiketByKode("TKT-999"));
    }

    @Test
    void testPengunjungTerdaftarDanDapatDiambil() {
        TamanBermain taman = new TamanBermain("Taman Ceria");
        taman.tambahPengunjung(new Pengunjung("CUST-123", "Julia Andini"));

        Pengunjung hasil = taman.getPengunjung("CUST-123");
        assertNotNull(hasil);
        assertEquals("Julia Andini", hasil.getNama());
    }
    @Test
void testKoleksiUnmodifiableMelemparUnsupportedOperationException() {
    TamanBermain taman = new TamanBermain("Taman Ceria");
    taman.bukaTamanBermain();

    assertThrows(UnsupportedOperationException.class,
            () -> taman.getDaftarTiket().add(null));
}

@Test
    void testIntegrationFileIoDenganAssert() throws Exception {
        TamanBermain taman = new TamanBermain("Taman Ceria");
        taman.bukaTamanBermain();

        String fileTestDat = "target/test_data_taman.dat";
        String fileTestLog = "target/test_log_transaksi.txt";

        java.util.List<tiketwahana.model.Tiket> daftarAwal = new java.util.ArrayList<>(taman.getDaftarTiket());
        assert !daftarAwal.isEmpty() : "Daftar tiket tidak boleh kosong";

        int jumlahBeli = 1;

        for (tiketwahana.model.Tiket tiketAwal : daftarAwal) {
            TamanBermain uji = new TamanBermain("Taman Ceria");
            uji.bukaTamanBermain();

            String kode = tiketAwal.getKodeTiket();
            int stokSebelum = uji.cariTiketByKode(kode).getStok();
            assert stokSebelum >= jumlahBeli : "Stok awal " + kode + " kurang dari jumlah beli";

            uji.catatTransaksi(uji.getPengunjung("CUST-001"), uji.cariTiketByKode(kode), jumlahBeli);
            uji.simpanDataKeFile(fileTestDat);

            TamanBermain hasilMuat = TamanBermain.muatDataDariFile(fileTestDat);
            assert !hasilMuat.getDaftarTiket().isEmpty() : "Daftar tiket setelah muat ulang tidak boleh kosong";
            
         
            int stokSesudah = hasilMuat.cariTiketByKode(kode).getStok();
            System.out.println(kode + " | sebelum=" + stokSebelum + " | sesudah=" + stokSesudah);
            assert stokSesudah == (stokSebelum - jumlahBeli)
                    : "Stok " + kode + " harus berkurang dari " + stokSebelum + " menjadi " + (stokSebelum - jumlahBeli);
        }

        assert taman.bacaLogTransaksi(fileTestLog).isEmpty() : "Log transaksi harus tercatat";
    }
}