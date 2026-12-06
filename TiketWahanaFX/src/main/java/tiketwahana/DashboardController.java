package tiketwahana;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private TamanBermain tamanCeria;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- Top & Bottom ---
    @FXML private Label lblJudulTaman;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- Tab 1: Tiket ---
    @FXML private ToggleGroup tgJenisTiket;
    @FXML private RadioButton rbReguler;
    @FXML private RadioButton rbVIP;
    @FXML private RadioButton rbVVIP;

    @FXML private TextField tfKodeTiket;
    @FXML private Label lblErrorKode;
    @FXML private TextField tfNamaWahana;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHargaDasar;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;
    @FXML private ComboBox<String> cbZona;
    @FXML private Label lblErrorZona;
    @FXML private DatePicker dpTanggalBerlaku;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkAktifDijual;

    @FXML private TextField tfCariTiket;
    @FXML private ListView<String> lvTiket;

    // --- Tab 2: Transaksi & Log ---
    @FXML private TextField tfIdPengunjung;
    @FXML private ComboBox<String> cbPilihTiket;
    @FXML private TextField tfJumlahBeli;
    @FXML private DatePicker dpTanggalTransaksi;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbZona.getItems().addAll("Zona Keluarga", "Zona Ekstrem", "Zona Anak", "Zona Air", "Zona VIP");
        dpTanggalBerlaku.setValue(LocalDate.now());
        dpTanggalTransaksi.setValue(LocalDate.now());
    }

    public void initData(TamanBermain taman, String namaPetugas, Runnable onLogout) {
        this.tamanCeria = taman;
        this.onLogoutCallback = onLogout;
        lblJudulTaman.setText(tamanCeria.getNamaTaman().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbReguler.isSelected()) {
            lblKhusus.setText("Diskon Hari Kerja (%):");
            tfKhusus.setPromptText("Contoh: 10 (0-100)");
        } else if (rbVIP.isSelected()) {
            lblKhusus.setText("Biaya Tambahan VIP (Rp):");
            tfKhusus.setPromptText("Contoh: 30000");
        } else {
            lblKhusus.setText("Biaya Layanan VVIP (Rp):");
            tfKhusus.setPromptText("Contoh: 50000");
        }
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    // Pemanfaatan parameter ActionEvent (getSource) untuk 2 tombol berbeda
    @FXML
    private void handleAksiTiket(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahTiket".equals(sumber.getId())) {
            prosesTambahTiket();
        } else if ("btnResetTiket".equals(sumber.getId())) {
            resetFormTiket();
            lblStatusBar.setText("Form tiket dibersihkan.");
        }
    }

    // Pemanfaatan parameter KeyEvent (KeyCode.ENTER)
    @FXML
    private void handleKeyFormTiket(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahTiket();
        }
    }

    private void prosesTambahTiket() {
        bersihkanErrorTiket();
        boolean isValid = true;

        String kode = tfKodeTiket.getText().trim().toUpperCase();
        String nama = tfNamaWahana.getText().trim();
        String teksHarga = tfHargaDasar.getText().trim();
        String teksStok = tfStok.getText().trim();
        String zona = cbZona.getValue();
        LocalDate tglBerlaku = dpTanggalBerlaku.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        // 1. Validasi Kode Tiket (Presence + Regex + Uniqueness)
        if (kode.isEmpty()) {
            setErrorField(tfKodeTiket, lblErrorKode, "Kode tiket wajib diisi.");
            isValid = false;
        } else if (!kode.matches("^TKT-\\d{3}$")) {
            setErrorField(tfKodeTiket, lblErrorKode, "Format kode harus TKT-XXX (contoh: TKT-005).");
            isValid = false;
        } else if (tamanCeria != null && tamanCeria.isKodeTiketTerdaftar(kode)) {
            setErrorField(tfKodeTiket, lblErrorKode, "Kode " + kode + " sudah terdaftar.");
            isValid = false;
        }

        // 2. Validasi Nama Wahana (Presence + Length)
        if (nama.isEmpty()) {
            setErrorField(tfNamaWahana, lblErrorNama, "Nama wahana wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaWahana, lblErrorNama, "Nama wahana minimal 3 karakter.");
            isValid = false;
        }

        // 3. Validasi Kolom Angka & Pilihan (Presence + Null Check)
        if (teksHarga.isEmpty()) {
            setErrorField(tfHargaDasar, lblErrorHarga, "Harga dasar wajib diisi.");
            isValid = false;
        }
        if (teksStok.isEmpty()) {
            setErrorField(tfStok, lblErrorStok, "Stok tiket wajib diisi.");
            isValid = false;
        }
        if (zona == null) {
            cbZona.setStyle("-fx-border-color: #dc2626;");
            lblErrorZona.setText("Pilih salah satu zona wahana.");
            isValid = false;
        }
        if (tglBerlaku == null) {
            dpTanggalBerlaku.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal berlaku wajib dipilih.");
            isValid = false;
        }
        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom atribut khusus wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Periksa Kolom Bertanda Merah",
                    "Ada isian form tiket yang belum lengkap atau belum sesuai format."
            );
            return;
        }

        // Error Handling berlapis: NumberFormatException, IllegalArgumentException, Exception
        try {
            double hargaDasar = Double.parseDouble(teksHarga);
            int stok = Integer.parseInt(teksStok);

            if (hargaDasar <= 0) {
                throw new IllegalArgumentException("Harga dasar harus lebih dari 0.");
            }
            if (stok < 0) {
                throw new IllegalArgumentException("Stok tiket tidak boleh negatif.");
            }

            Tiket tiketBaru;
            if (rbReguler.isSelected()) {
                double diskon = Double.parseDouble(teksKhusus);
                if (diskon < 0 || diskon > 100) {
                    throw new IllegalArgumentException("Diskon harus berada di rentang 0 - 100%.");
                }
                tiketBaru = new TiketReguler(kode, nama, hargaDasar, stok, diskon);
            } else if (rbVIP.isSelected()) {
                double biayaVIP = Double.parseDouble(teksKhusus);
                if (biayaVIP < 0) {
                    throw new IllegalArgumentException("Biaya tambahan VIP tidak boleh negatif.");
                }
                tiketBaru = new TiketVIP(kode, nama, hargaDasar, stok, true, biayaVIP);
            } else {
                double biayaVVIP = Double.parseDouble(teksKhusus);
                if (biayaVVIP < 0) {
                    throw new IllegalArgumentException("Biaya layanan VVIP tidak boleh negatif.");
                }
                tiketBaru = new TiketVVIP(kode, nama, hargaDasar, stok, true, biayaVVIP);
            }

            tamanCeria.tambahTiket(tiketBaru);
            resetFormTiket();
            refreshSemuaTampilan();
            lblStatusBar.setText("Tiket " + kode + " (" + nama + ") berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Tiket Wahana Tersimpan",
                    "Tiket " + kode + " - " + nama + " berhasil ditambahkan ke " + tamanCeria.getNamaTaman() + "."
            );
        } catch (NumberFormatException e) {
            setErrorField(tfHargaDasar, lblErrorHarga, "Pastikan input angka valid.");
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Tipe Data",
                    "NumberFormatException",
                    "Masukkan format angka yang valid pada kolom harga, stok, atau atribut khusus."
            );
        } catch (IllegalArgumentException e) {
            setErrorField(tfStok, lblErrorStok, e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Aturan Bisnis Dilanggar",
                    "Nilai Tidak Valid",
                    e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Gagal Menambah Tiket",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListTiket(tfCariTiket.getText());
        lblStatusBar.setText("Filter pencarian: \"" + tfCariTiket.getText() + "\"");
    }

    // Pemanfaatan parameter MouseEvent (getClickCount, getButton, getX, getY)
    @FXML
    private void handleKlikDaftarTiket(MouseEvent event) {
        int idxList = lvTiket.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size() || tamanCeria == null) {
            return;
        }
        Tiket terpilih = tamanCeria.getTiketInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Detail Tiket Wahana",
                    terpilih.getNamaWahana() + " (" + terpilih.getKodeTiket() + ")",
                    terpilih.getInfoTeks()
            );
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f)",
                    terpilih.getNamaWahana(), event.getX(), event.getY()
            ));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Tiket",
                "Pencarian Kode atau Nama Wahana",
                "Masukkan kode tiket (cth: TKT-001) atau nama wahana:",
                ""
        );
        hasil.ifPresent(kata -> {
            if (kata.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Kata kunci pencarian tidak boleh kosong.");
                return;
            }
            try {
                Tiket ditemukan = tamanCeria.cariTiketObjek(kata);
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Tiket Ditemukan",
                        ditemukan.getNamaWahana(),
                        ditemukan.getInfoTeks()
                );
            } catch (TiketTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Tidak Ditemukan",
                        "TiketTidakDitemukanException",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void handlePilihZonaDialog(ActionEvent event) {
        List<String> opsiZona = List.of("Semua Zona", "Zona Keluarga", "Zona Ekstrem", "Zona Anak", "Zona Air", "Zona VIP");
        Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                "Pilih Zona Wahana",
                "Filter Cepat Berdasarkan Zona",
                "Pilih zona yang ingin difilter pada daftar:",
                "Semua Zona",
                opsiZona
        );
        pilihan.ifPresent(z -> {
            if ("Semua Zona".equals(z)) {
                tfCariTiket.clear();
                muatListTiket("");
            } else {
                tfCariTiket.setText(z);
                muatListTiket(z);
            }
            lblStatusBar.setText("Menampilkan filter zona: " + z);
        });
    }

    @FXML
    private void handleHapusTiket(ActionEvent event) {
        int idxList = lvTiket.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih", "Pilih tiket pada daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Tiket target = tamanCeria.getTiketInt(idxAsli);
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Tiket: " + target.getNamaWahana(),
                "Apakah Anda yakin ingin menghapus tiket " + target.getKodeTiket() + " secara permanen?"
        );

        if (setuju) {
            tamanCeria.hapusTiket(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Tiket " + target.getKodeTiket() + " berhasil dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data tiket telah dihapus.");
        }
    }

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        String idPengunjung = tfIdPengunjung.getText().trim();
        int idxTiket = cbPilihTiket.getSelectionModel().getSelectedIndex();
        String teksJumlah = tfJumlahBeli.getText().trim();
        LocalDate tgl = dpTanggalTransaksi.getValue();

        if (idPengunjung.isEmpty() || idxTiket < 0 || teksJumlah.isEmpty() || tgl == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Form Belum Lengkap",
                    "Lengkapi ID pengunjung, pilihan tiket, jumlah tiket, dan tanggal transaksi."
            );
            return;
        }

        try {
            int jumlah = Integer.parseInt(teksJumlah);
            if (jumlah <= 0) {
                throw new IllegalArgumentException("Jumlah tiket yang dibeli minimal 1.");
            }

            Pengunjung pengunjung = tamanCeria.getPengunjung(idPengunjung);
            if (pengunjung == null) {
                throw new IllegalArgumentException("Pengunjung dengan ID \"" + idPengunjung + "\" tidak ditemukan.");
            }

            Tiket tiketDipilih = tamanCeria.getTiketInt(idxTiket);
            String struk = TransaksiPembelian.prosesTransaksiGUI(pengunjung, tiketDipilih, jumlah, tgl);
            taLogTransaksi.setText(tamanCeria.bacaLogTransaksiTeks());
            lblStatusBar.setText("Transaksi berhasil dicatat untuk " + pengunjung.getNama() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pembelian", "Transaksi Berhasil", struk);
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Input Tidak Valid", "Jumlah tiket harus berupa angka bulat.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Transaksi", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(tamanCeria.bacaLogTransaksiTeks());
        lblStatusBar.setText("Log transaksi diperbarui.");
    }

    @FXML
    private void handleUbahNamaTaman(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Taman",
                "Pembaruan Identitas Taman Bermain",
                "Masukkan nama taman baru:",
                tamanCeria.getNamaTaman()
        );
        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek", "Nama taman minimal 3 karakter.");
                return;
            }
            tamanCeria.setNamaTaman(namaBaru.trim());
            lblJudulTaman.setText(tamanCeria.getNamaTaman().toUpperCase());
            lblStatusBar.setText("Nama taman diubah menjadi: " + namaBaru.trim());
        });
    }

    @FXML
    public void handleSimpanData() {
        tamanCeria.simpanDataKeFile();
        lblStatusBar.setText("Data berhasil disimpan ke file.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil", "Data Taman Ceria berhasil disimpan.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Simpan data dan kembali ke halaman Login?"
        );
        if (setuju && onLogoutCallback != null) {
            tamanCeria.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListTiket(tfCariTiket.getText());
        cbPilihTiket.getItems().clear();
        for (Tiket t : tamanCeria.getDaftarTiket()) {
            cbPilihTiket.getItems().add(t.getKodeTiket() + " - " + t.getNamaWahana());
        }
        taLogTransaksi.setText(tamanCeria.bacaLogTransaksiTeks());
        lblStatistik.setText("Total Tiket: " + tamanCeria.getJumlahTiket());
    }

    private void muatListTiket(String filter) {
        lvTiket.getItems().clear();
        indeksTampil.clear();
        if (tamanCeria == null) return;

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Tiket> semua = tamanCeria.getDaftarTiket();
        for (int i = 0; i < semua.size(); i++) {
            Tiket t = semua.get(i);
            String teks = t.getInfoTeks();
            if (kunci.isEmpty()
                    || t.getKodeTiket().toLowerCase().contains(kunci)
                    || t.getNamaWahana().toLowerCase().contains(kunci)
                    || teks.toLowerCase().contains(kunci)) {
                lvTiket.getItems().add((indeksTampil.size() + 1) + ". " + teks);
                indeksTampil.add(i);
            }
        }
    }

    private void resetFormTiket() {
        tfKodeTiket.clear();
        tfNamaWahana.clear();
        tfHargaDasar.clear();
        tfStok.clear();
        cbZona.getSelectionModel().clearSelection();
        dpTanggalBerlaku.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkAktifDijual.setSelected(true);
        rbReguler.setSelected(true);
        handlePilihJenis(null);
        bersihkanErrorTiket();
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorTiket() {
        tfKodeTiket.setStyle(""); lblErrorKode.setText("");
        tfNamaWahana.setStyle(""); lblErrorNama.setText("");
        tfHargaDasar.setStyle(""); lblErrorHarga.setText("");
        tfStok.setStyle(""); lblErrorStok.setText("");
        cbZona.setStyle(""); lblErrorZona.setText("");
        dpTanggalBerlaku.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle(""); lblErrorKhusus.setText("");
    }
}