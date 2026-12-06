package tiketwahana;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class TiketWahana extends Application {

    private TamanBermain tamanCeria;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarTiket;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi TamanBermain & Deserialization data lama
        tamanCeria = new TamanBermain("Taman Ceria");
        tamanCeria.bukaTamanBermain();
        tamanCeria.muatDataDariFile();

        // Data awal jika belum ada data tersimpan (memastikan minimal 3-5 objek tampil di GUI)
        if (tamanCeria.getJumlahTiket() == 0) {
            try {
                tamanCeria.tambahTiket(new TiketReguler("TKT-001", "Bianglala", 50000, 10, 10));
                tamanCeria.tambahTiket(new TiketVIP("TKT-002", "Roller Coaster", 120000, 5, true, 30000));
                tamanCeria.tambahTiket(new TiketReguler("TKT-003", "Rumah Hantu", 40000, 8, 5));
                tamanCeria.tambahTiket(new TiketVVIP("TKT-004", "Kora-Kora VVIP", 200000, 3, true, 50000));

                tamanCeria.tambahPengunjung(new Pengunjung("CUST-001", "Budi Santoso"));
                tamanCeria.tambahPengunjung(new Pengunjung("CUST-002", "Siti Aminah"));
                tamanCeria.tambahPengunjung(new Pengunjung("CUST-003", "Ahmad Fauzi"));
            } catch (Exception e) {
                System.out.println("Error inisialisasi data awal: " + e.getMessage());
            }
        }

        // Bangun 2 Scene dalam 1 Stage
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Pengaturan Stage awal (Halaman Login)
        primaryStage.setTitle("Taman Ceria - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Auto-save Serialization saat window ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            tamanCeria.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    // SCENE 1: HALAMAN LOGIN (VBox, GridPane, HBox + Label, TextField, PasswordField, Button)
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #faf7ff;");

        Label lblJudul = new Label("TAMAN CERIA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4c1d95;");

        Label lblSubjudul = new Label("Login petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #5b21b6;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #ede9fe; -fx-text-fill: #3b0764;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanTiket();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Taman Ceria - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(840);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
        });

        // 2. MouseEvent (Hover)
        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #6d28d9; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent (Shortcut ESC)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #4c1d95;");
            }
        });

        return scene;
    }

    // SCENE 2: DASHBOARD UTAMA (BorderPane, HBox, VBox, GridPane + ComboBox & TextArea)
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // TOP: Navbar (HBox)
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #4c1d95;");

        Label lblAppTitle = new Label("TAMAN CERIA DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #ede9fe; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // LEFT: Sidebar (VBox)
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #f5f3ff; -fx-border-color: #ddd6fe; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #4c1d95;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnBeliDemo = new Button("Catat Transaksi (CUST-001)");
        btnBeliDemo.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar tiket untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnBeliDemo, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // CENTER: Form Tambah Tiket + Live Search + TextArea (VBox + GridPane + HBox)
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));
        kontenUtama.setStyle("-fx-background-color: #ffffff;");

        Label lblFormHeader = new Label("Tambah Tiket Wahana Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4c1d95;");

        GridPane gridTiket = new GridPane();
        gridTiket.setHgap(10);
        gridTiket.setVgap(8);

        ComboBox<String> cbTipe = new ComboBox<>();
        cbTipe.getItems().addAll("Tiket Reguler", "Tiket VIP", "Tiket VVIP");
        cbTipe.setValue("Tiket Reguler");
        cbTipe.setPrefWidth(220);

        TextField tfKode = new TextField();
        tfKode.setPromptText("Contoh: TKT-005");
        tfKode.setPrefWidth(220);

        TextField tfWahana = new TextField();
        tfWahana.setPromptText("Nama wahana (misal: Komidi Putar)");

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Harga dasar (misal: 60000)");

        TextField tfStok = new TextField();
        tfStok.setPromptText("Stok tiket (misal: 15)");

        Label lblKhusus = new Label("Diskon Hari Kerja (%):");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 10");

        Button btnTambah = new Button("Tambah Tiket");
        btnTambah.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; -fx-font-weight: bold;");

        gridTiket.add(new Label("Jenis Tiket:"), 0, 0);
        gridTiket.add(cbTipe, 1, 0);
        gridTiket.add(new Label("Kode Tiket:"), 0, 1);
        gridTiket.add(tfKode, 1, 1);
        gridTiket.add(new Label("Nama Wahana:"), 0, 2);
        gridTiket.add(tfWahana, 1, 2);
        gridTiket.add(new Label("Harga Dasar (Rp):"), 0, 3);
        gridTiket.add(tfHarga, 1, 3);
        gridTiket.add(new Label("Stok Tiket:"), 0, 4);
        gridTiket.add(tfStok, 1, 4);
        gridTiket.add(lblKhusus, 0, 5);
        gridTiket.add(tfKhusus, 1, 5);
        gridTiket.add(btnTambah, 1, 6);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama/kode wahana untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Tiket:"), tfCari);

        taDaftarTiket = new TextArea();
        taDaftarTiket.setEditable(false);
        taDaftarTiket.setPrefRowCount(8);
        taDaftarTiket.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarTiket, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridTiket, barCari, taDaftarTiket);
        rootDashboard.setCenter(kontenUtama);

        // BOTTOM: Status Bar (HBox)
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f5f3ff; -fx-border-color: #ddd6fe; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // EVENT 1: ActionEvent ComboBox ubah label parameter khusus
        cbTipe.setOnAction(event -> {
            String tipe = cbTipe.getValue();
            if ("Tiket Reguler".equals(tipe)) {
                lblKhusus.setText("Diskon Hari Kerja (%):");
                tfKhusus.setPromptText("Contoh: 10");
            } else if ("Tiket VIP".equals(tipe)) {
                lblKhusus.setText("Biaya Fasilitas VIP (Rp):");
                tfKhusus.setPromptText("Contoh: 30000");
            } else {
                lblKhusus.setText("Biaya Souvenir VVIP (Rp):");
                tfKhusus.setPromptText("Contoh: 50000");
            }
        });

        // EVENT 2: ActionEvent tambah objek Tiket ke tamanCeria
        btnTambah.setOnAction(event -> {
            try {
                String tipe = cbTipe.getValue();
                String kode = tfKode.getText().trim();
                String wahana = tfWahana.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());

                if (kode.isEmpty() || wahana.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Kode, nama wahana, dan atribut khusus wajib diisi!");
                    return;
                }

                if ("Tiket Reguler".equals(tipe)) {
                    double diskon = Double.parseDouble(tfKhusus.getText().trim());
                    tamanCeria.tambahTiket(new TiketReguler(kode, wahana, harga, stok, diskon));
                } else if ("Tiket VIP".equals(tipe)) {
                    double biayaVip = Double.parseDouble(tfKhusus.getText().trim());
                    tamanCeria.tambahTiket(new TiketVIP(kode, wahana, harga, stok, true, biayaVip));
                } else {
                    double biayaSouvenir = Double.parseDouble(tfKhusus.getText().trim());
                    tamanCeria.tambahTiket(new TiketVVIP(kode, wahana, harga, stok, true, biayaSouvenir));
                }

                tfKode.clear();
                tfWahana.clear();
                tfHarga.clear();
                tfStok.clear();
                tfKhusus.clear();
                perbaruiTampilanTiket();
                lblStatusBar.setText("Sukses: Tiket \"" + wahana + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga, stok, dan nilai khusus harus berupa angka valid!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // EVENT 3: ActionEvent simpan Serialization, transaksi log, refresh, & logout
        btnSimpanFile.setOnAction(event -> {
            tamanCeria.simpanDataKeFile();
            lblStatusBar.setText("Data tiket & pengunjung berhasil disimpan ke data_taman.dat.");
        });

        btnBeliDemo.setOnAction(event -> {
            Pengunjung pembeli = tamanCeria.getPengunjung("CUST-001");
            if (pembeli != null && tamanCeria.getJumlahTiket() > 0) {
                Tiket tiketDipilih = tamanCeria.getTiketInt(0);
                TransaksiPembelian.prosesBeli(pembeli, tiketDipilih);
                lblStatusBar.setText("Transaksi " + pembeli.getNama() + " tercatat ke log_transaksi.txt.");
            } else {
                lblStatusBar.setText("Gagal: Data pengunjung CUST-001 atau tiket belum tersedia.");
            }
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanTiket();
            lblStatusBar.setText("Daftar tiket berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            tamanCeria.simpanDataKeFile();
            primaryStage.setTitle("Taman Ceria - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // EVENT 4: KeyEvent Live Search
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarTiket.setText(tamanCeria.cariTiketLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // EVENT 5: MouseEvent Hover & Double-Click
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #6d28d9; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan tiket wahana baru ke Taman Ceria.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarTiket.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanTiket();
                lblStatusBar.setText("Double-click terdeteksi: Daftar tiket disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 580);
    }

    private void perbaruiTampilanTiket() {
        taDaftarTiket.setText(tamanCeria.getSemuaTiketTeks());
        lblStatistik.setText(
                "Nama: " + tamanCeria.getNamaTaman() + "\n"
                + "Total Tiket : " + tamanCeria.getJumlahTiket() + "\n"
                + "Pengunjung  : " + tamanCeria.getJumlahPengunjung()
        );
        taDaftarTiket.setStyle("-fx-font-family: 'Consolas', 'Monospaced', monospace; -fx-font-size: 12px;");
    }

    public static void main(String[] args) {
        launch(args);
    }
    
}