package tiketwahana.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import tiketwahana.model.Pengunjung;
import tiketwahana.model.TamanBermain;
import tiketwahana.model.Tiket;
import tiketwahana.model.TiketReguler;
import tiketwahana.model.TiketTidakDitemukanException;
import tiketwahana.model.TiketVIP;
import tiketwahana.model.TiketVVIP;
import tiketwahana.model.TransaksiPembelian;
import tiketwahana.view.DialogHelper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller halaman dashboard petugas loket Taman Ceria.
 * Mengatur interaksi antarmuka JavaFX, validasi input, transaksi, serta penanganan alert error I/O.
 */
public class DashboardController {

    private static final String FILE_DATA_DAT = "data_taman_ceria.dat";
    private static final String FILE_LOG_TXT = "log_transaksi_taman_ceria.txt";
    private static final String TIPE_REGULER = "REGULER";
    private static final String TIPE_VIP = "VIP";
    private static final String TIPE_VVIP = "VVIP";
    private static final int DISKON_REGULER_DEFAULT = 10;
    private static final double BIAYA_FASILITAS_VIP_DEFAULT = 30000.0;
    private static final double BIAYA_ASURANSI_VVIP_DEFAULT = 100000.0;

    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusTaman;
    @FXML private Label lblTotalPendapatan;
    @FXML private Label lblErrorKode;
    @FXML private Label lblErrorNama;
    @FXML private Label lblErrorHarga;
    @FXML private Label lblErrorStok;
    @FXML private Label lblErrorZona;
    @FXML private Label lblKhusus;
    @FXML private Label lblErrorKhusus;

    @FXML private RadioButton rbReguler;
    @FXML private RadioButton rbVIP;
    @FXML private RadioButton rbVVIP;

    @FXML private TextField tfCariTiket;
    @FXML private TextField tfKodeTiket;
    @FXML private TextField tfNamaWahana;
    @FXML private TextField tfHargaDasar;
    @FXML private TextField tfHargaTiket;
    @FXML private TextField tfStokTiket;
    @FXML private TextField tfKhusus;
    @FXML private ComboBox<String> cbTipeTiket;
    @FXML private ComboBox<String> cbZonaWahana;
    @FXML private DatePicker dpTanggalBerlaku;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkAktifDijual;

    @FXML private TableView<Tiket> tblTiket;
    @FXML private TableColumn<Tiket, String> colKode;
    @FXML private TableColumn<Tiket, String> colNama;
    @FXML private TableColumn<Tiket, String> colTipe;
    @FXML private TableColumn<Tiket, Double> colHarga;
    @FXML private TableColumn<Tiket, Integer> colStok;

    @FXML private ComboBox<Pengunjung> cbPengunjung;
    @FXML private ComboBox<Tiket> cbTiketTransaksi;
    @FXML private TextField tfJumlahBeli;
    @FXML private TextArea taLogTransaksi;

    private TamanBermain model;
    private Runnable onLogout;
    private final ObservableList<Tiket> observableTiket = FXCollections.observableArrayList();

    /**
     * Menginisialisasi komponen kontrol dan listener setelah FXML selesai dimuat.
     */
    @FXML
    public void initialize() {
        if (cbTipeTiket != null) {
            cbTipeTiket.setItems(FXCollections.observableArrayList(TIPE_REGULER, TIPE_VIP, TIPE_VVIP));
            cbTipeTiket.getSelectionModel().selectFirst();
        }
        if (cbZonaWahana != null) {
            cbZonaWahana.setItems(FXCollections.observableArrayList("Zona Reguler", "Zona VIP", "Zona VVIP"));
        }
        setupKolomTabel();
        setupPencarianLangsung();
    }

    /**
     * Menyuntikkan objek model TamanBermain ke dalam controller.
     *
     * @param model instance model utama aplikasi
     * @throws IllegalArgumentException jika model bernilai null
     */
    public void setModel(TamanBermain model) {
        if (model == null) {
            throw new IllegalArgumentException("Model TamanBermain tidak boleh null.");
        }
        this.model = model;
        this.model.bukaTamanBermain();
        refreshSemuaTampilan();
    }

    /**
     * Menampilkan nama petugas aktif pada label header dashboard.
     *
     * @param namaPetugas nama atau username petugas yang sedang login
     */
    public void setNamaPetugas(String namaPetugas) {
        if (lblPetugasAktif != null && namaPetugas != null && !namaPetugas.isBlank()) {
            lblPetugasAktif.setText("Petugas: " + namaPetugas.trim());
        }
    }

    /**
     * Mengatur aksi callback ketika tombol logout ditekan.
     *
     * @param onLogout runnable yang dijalankan saat keluar dari dashboard
     */
    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    @FXML
    private void handleKeyFormTiket(KeyEvent event) {
        // Handler keyboard pada form tambah tiket
    }

    @FXML
    private void handleAksiTiket(ActionEvent event) {
        Object sumber = event == null ? null : event.getSource();
        if (sumber instanceof javafx.scene.control.Button btn && "btnResetForm".equals(btn.getId())) {
            bersihkanFormTiket();
            return;
        }
        handleTambahTiket();
    }

    @FXML
    private void handleTambahTiket() {
        try {
            pastikanModelTersedia();
            Tiket tiketBaru = bangunTiketDariInput();
            model.tambahTiket(tiketBaru);
            refreshSemuaTampilan();
            bersihkanFormTiket();
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sukses", null, "Tiket baru berhasil ditambahkan.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Validasi Gagal", null, e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menambah Tiket", null, e.getMessage());
        }
    }

    @FXML
    private void handleHapusTiketTerpilih() {
        try {
            pastikanModelTersedia();
            Tiket terpilih = ambilTiketTerpilihAtauCari();
            Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Konfirmasi Hapus");
            alert.setHeaderText(null);
            alert.setContentText("Hapus tiket " + terpilih.getKodeTiket() + " (" + terpilih.getNamaWahana() + ")?");
            Optional<ButtonType> hasil = alert.showAndWait();
            if (hasil.isEmpty() || hasil.get() != ButtonType.OK) {
                return;
            }
            model.hapusTiketByKode(terpilih.getKodeTiket());
            refreshSemuaTampilan();
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil", null, "Tiket berhasil dihapus.");
        } catch (TiketTidakDitemukanException | IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Hapus Gagal", null, e.getMessage());
        }
    }

    @FXML
    private void handleHapusTerpilih() {
        handleHapusTiketTerpilih();
    }

    @FXML
    private void handleCariDialog() {
        try {
            pastikanModelTersedia();
            TextInputDialog dialog = new TextInputDialog(ambilTeks(tfCariTiket));
            dialog.setTitle("Cari Tiket");
            dialog.setHeaderText(null);
            dialog.setContentText("Masukkan kode atau nama wahana:");
            Optional<String> hasil = dialog.showAndWait();
            if (hasil.isPresent()) {
                String kataKunci = hasil.get().trim();
                if (tfCariTiket != null) {
                    tfCariTiket.setText(kataKunci);
                }
                saringTabelTiket(kataKunci);
            }
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pencarian Gagal", null, e.getMessage());
        }
    }

    @FXML
    private void handleKlikDaftarTiket(MouseEvent event) {
        if (event != null && event.getClickCount() == 2) {
            // Aksi klik ganda pada daftar tiket
        }
    }

    @FXML
    private void handleInfoZona() {
        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Info Zona Wahana",
                null,
                "Zona tersedia: Reguler, VIP, dan VVIP di area "
                        + (model == null ? "Taman Ceria" : model.getNamaTaman()) + "."
        );
    }

    @FXML
    private void handleProsesTransaksi() {
        try {
            pastikanModelTersedia();
            Pengunjung pengunjung = ambilPengunjungTerpilih();
            Tiket tiket = ambilTiketTransaksiTerpilih();
            int jumlah = parseBilanganBulatPositif(ambilTeks(tfJumlahBeli), "Jumlah tiket");

            TransaksiPembelian transaksi = model.catatTransaksi(pengunjung, tiket, jumlah);
            String barisLog = formatBarisLog(transaksi);
            model.tulisLogTransaksi(FILE_LOG_TXT, barisLog);

            refreshSemuaTampilan();
            if (tfJumlahBeli != null) {
                tfJumlahBeli.clear();
            }
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Transaksi Berhasil",
                    null,
                    "Total bayar: Rp " + String.format("%,.0f", transaksi.getTotalBayar())
            );
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Transaksi Gagal", null, e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menulis Log", null,
                    "Terjadi kesalahan saat menyimpan log transaksi: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog() {
        try {
            pastikanModelTersedia();
            muatUlangAreaLog();
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Log Dimuat", null,
                    "Riwayat log diperbarui dari " + FILE_LOG_TXT);
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat Log", null, e.getMessage());
        }
    }

    @FXML
    private void handleSimpanData() {
        try {
            pastikanModelTersedia();
            model.simpanDataKeFile(FILE_DATA_DAT);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Simpan Berhasil", null,
                    "Data tersimpan ke berkas " + FILE_DATA_DAT);
        } catch (IllegalArgumentException | IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan Data", null, e.getMessage());
        }
    }

    @FXML
    private void handleMuatData() {
        try {
            TamanBermain dataDimuat = TamanBermain.muatDataDariFile(FILE_DATA_DAT);
            this.model = dataDimuat;
            this.model.bukaTamanBermain();
            refreshSemuaTampilan();
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Muat Berhasil", null,
                    "Data berhasil dimuat dari " + FILE_DATA_DAT);
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat Data", null,
                    "Tidak dapat memuat berkas data: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        if (onLogout != null) {
            onLogout.run();
        }
    }

    @FXML
    private void handleAksiHeader(ActionEvent event) {
        // Aksi tombol/menu header
    }

    private void pastikanModelTersedia() {
        if (model == null) {
            throw new IllegalArgumentException("Model belum diinisialisasi.");
        }
    }

    private void setupKolomTabel() {
        if (colKode != null) {
            colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKodeTiket()));
        }
        if (colNama != null) {
            colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaWahana()));
        }
        if (colTipe != null) {
            colTipe.setCellValueFactory(c -> new SimpleStringProperty(tentukanLabelTipe(c.getValue())));
        }
        if (colHarga != null) {
            colHarga.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().hitungHargaTiket()).asObject());
        }
        if (colStok != null) {
            colStok.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStok()).asObject());
        }
        if (tblTiket != null) {
            tblTiket.setItems(observableTiket);
        }
    }

    private void setupPencarianLangsung() {
        if (tfCariTiket != null) {
            tfCariTiket.textProperty().addListener((obs, oldVal, newVal) -> saringTabelTiket(newVal));
        }
    }

    private void saringTabelTiket(String kataKunci) {
        if (model == null) {
            return;
        }
        String query = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Tiket> hasil = model.getDaftarTiket().stream()
                .filter(t -> query.isEmpty()
                        || t.getKodeTiket().toLowerCase().contains(query)
                        || t.getNamaWahana().toLowerCase().contains(query))
                .collect(Collectors.toList());
        observableTiket.setAll(hasil);
    }

    private Tiket bangunTiketDariInput() throws Exception {
        String kode = ambilTeks(tfKodeTiket);
        String nama = ambilTeks(tfNamaWahana);
        String tipe = tentukanTipeTerpilih();
        String rawHarga = ambilTeks(tfHargaDasar).isEmpty() ? ambilTeks(tfHargaTiket) : ambilTeks(tfHargaDasar);
        double harga = parseHargaPositif(rawHarga);
        int stok = parseBilanganBulatPositif(ambilTeks(tfStokTiket), "Stok tiket");

        if (kode.isEmpty() || nama.isEmpty() || tipe == null || tipe.isBlank()) {
            throw new IllegalArgumentException("Kode tiket, nama wahana, dan tipe tiket wajib diisi.");
        }

        return switch (tipe.toUpperCase()) {
            case TIPE_REGULER -> new TiketReguler(kode, nama, harga, stok, DISKON_REGULER_DEFAULT);
            case TIPE_VIP -> new TiketVIP(kode, nama, harga, stok, true, BIAYA_FASILITAS_VIP_DEFAULT);
            case TIPE_VVIP -> new TiketVVIP(kode, nama, harga, stok, true, BIAYA_ASURANSI_VVIP_DEFAULT);
            default -> throw new IllegalArgumentException("Tipe tiket tidak dikenali: " + tipe);
        };
    }

    private String tentukanTipeTerpilih() {
        if (rbVVIP != null && rbVVIP.isSelected()) {
            return TIPE_VVIP;
        }
        if (rbVIP != null && rbVIP.isSelected()) {
            return TIPE_VIP;
        }
        if (rbReguler != null && rbReguler.isSelected()) {
            return TIPE_REGULER;
        }
        return cbTipeTiket == null ? TIPE_REGULER : cbTipeTiket.getValue();
    }

    private Tiket ambilTiketTerpilihAtauCari() throws TiketTidakDitemukanException {
        if (tblTiket != null && tblTiket.getSelectionModel().getSelectedItem() != null) {
            return tblTiket.getSelectionModel().getSelectedItem();
        }
        String kode = ambilTeks(tfKodeTiket);
        if (kode.isEmpty()) {
            throw new IllegalArgumentException("Pilih baris tiket pada tabel atau isi kode tiket.");
        }
        return model.cariTiketByKode(kode);
    }

    private Pengunjung ambilPengunjungTerpilih() {
        Pengunjung p = cbPengunjung == null ? null : cbPengunjung.getValue();
        if (p == null) {
            throw new IllegalArgumentException("Silakan pilih pengunjung terlebih dahulu.");
        }
        return p;
    }

    private Tiket ambilTiketTransaksiTerpilih() {
        Tiket t = cbTiketTransaksi == null ? null : cbTiketTransaksi.getValue();
        if (t == null) {
            throw new IllegalArgumentException("Silakan pilih tiket terlebih dahulu.");
        }
        return t;
    }

    private double parseHargaPositif(String raw) {
        try {
            double nilai = Double.parseDouble(raw);
            if (nilai <= 0) {
                throw new IllegalArgumentException("Harga tiket harus lebih besar dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga tiket harus berupa angka yang valid.");
        }
    }

    private int parseBilanganBulatPositif(String raw, String namaField) {
        try {
            int nilai = Integer.parseInt(raw);
            if (nilai <= 0) {
                throw new IllegalArgumentException(namaField + " harus lebih besar dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa bilangan bulat yang valid.");
        }
    }

    private String tentukanLabelTipe(Tiket tiket) {
        if (tiket instanceof TiketVVIP) {
            return TIPE_VVIP;
        }
        if (tiket instanceof TiketVIP) {
            return TIPE_VIP;
        }
        return TIPE_REGULER;
    }

    private String formatBarisLog(TransaksiPembelian transaksi) {
        return LocalDateTime.now()
                + " | Pengunjung: " + transaksi.getPengunjung().getIdPengunjung()
                + " (" + transaksi.getPengunjung().getNama() + ")"
                + " | Tiket: " + transaksi.getTiket().getKodeTiket()
                + " | Total: " + transaksi.getTotalBayar();
    }

    private void bersihkanFormTiket() {
        if (tfKodeTiket != null) {
            tfKodeTiket.clear();
        }
        if (tfNamaWahana != null) {
            tfNamaWahana.clear();
        }
        if (tfHargaDasar != null) {
            tfHargaDasar.clear();
        }
        if (tfHargaTiket != null) {
            tfHargaTiket.clear();
        }
        if (tfStokTiket != null) {
            tfStokTiket.clear();
        }
        if (tfKhusus != null) {
            tfKhusus.clear();
        }
        if (taCatatan != null) {
            taCatatan.clear();
        }
        if (dpTanggalBerlaku != null) {
            dpTanggalBerlaku.setValue(null);
        }
        if (chkAktifDijual != null) {
            chkAktifDijual.setSelected(true);
        }
    }

    private void refreshSemuaTampilan() {
        if (model == null) {
            return;
        }
        saringTabelTiket(tfCariTiket == null ? "" : tfCariTiket.getText());

        if (cbPengunjung != null) {
            cbPengunjung.setItems(FXCollections.observableArrayList(model.getDaftarPengunjung()));
            if (!cbPengunjung.getItems().isEmpty() && cbPengunjung.getValue() == null) {
                cbPengunjung.getSelectionModel().selectFirst();
            }
        }
        if (cbTiketTransaksi != null) {
            cbTiketTransaksi.setItems(FXCollections.observableArrayList(model.getDaftarTiket()));
            if (!cbTiketTransaksi.getItems().isEmpty() && cbTiketTransaksi.getValue() == null) {
                cbTiketTransaksi.getSelectionModel().selectFirst();
            }
        }
        if (lblStatusTaman != null) {
            lblStatusTaman.setText("Status: " + (model.isBuka() ? "BUKA" : "TUTUP"));
        }
        if (lblTotalPendapatan != null) {
            double total = model.getRiwayatTransaksi().stream()
                    .mapToDouble(TransaksiPembelian::getTotalBayar)
                    .sum();
            lblTotalPendapatan.setText("Total Pendapatan: Rp " + String.format("%,.0f", total));
        }
        muatUlangAreaLog();
    }

    private void muatUlangAreaLog() {
        if (taLogTransaksi == null || model == null) {
            return;
        }
        try {
            List<String> lines = model.bacaLogTransaksi(FILE_LOG_TXT);
            taLogTransaksi.setText(String.join(System.lineSeparator(), lines));
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Membaca Log", null,
                    "Tidak dapat membaca berkas log: " + e.getMessage());
        }
    }

    private String ambilTeks(TextField field) {
        return field == null || field.getText() == null ? "" : field.getText().trim();
    }
}