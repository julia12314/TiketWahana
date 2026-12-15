/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.model;
import java.io.Serializable;
import java.util.Objects;

/**
 *
 * @author USER
 */
public class Pengunjung implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idPengunjung;
    private String nama;

    public Pengunjung(String idPengunjung, String nama) {
        if (idPengunjung == null || idPengunjung.isBlank()) {
            throw new IllegalArgumentException("ID pengunjung tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengunjung tidak boleh kosong.");
        }
        this.idPengunjung = idPengunjung.trim();
        this.nama = nama.trim();
    }

    public String getIdPengunjung() {
        return idPengunjung;
    }

    public void setIdPengunjung(String idPengunjung) {
        if (idPengunjung == null || idPengunjung.isBlank()) {
            throw new IllegalArgumentException("ID pengunjung tidak boleh kosong.");
        }
        this.idPengunjung = idPengunjung.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengunjung tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + idPengunjung + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pengunjung that)) return false;
        return Objects.equals(idPengunjung, that.idPengunjung);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPengunjung);
    }
}
