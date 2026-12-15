/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;
import java.io.Serializable;


/**
 *
 * @author USER
 */
public class ZonaWahana implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaZona;
    private int kapasitasMaksimal;

    public ZonaWahana(String namaZona, int kapasitasMaksimal) {
        if (namaZona == null || namaZona.isBlank()) {
            throw new IllegalArgumentException("Nama zona tidak boleh kosong.");
        }
        if (kapasitasMaksimal <= 0) {
            throw new IllegalArgumentException("Kapasitas zona harus lebih dari 0.");
        }
        this.namaZona = namaZona.trim();
        this.kapasitasMaksimal = kapasitasMaksimal;
    }

    public String getNamaZona() {
        return namaZona;
    }

    public int getKapasitasMaksimal() {
        return kapasitasMaksimal;
    }

    public String infoPembukaan() {
        return "- Zona \"" + namaZona + "\" dibuka, Kapasitas: " + kapasitasMaksimal + " orang.";
    }

    @Override
    public String toString() {
        return namaZona + " (Kap: " + kapasitasMaksimal + ")";
    }
}
