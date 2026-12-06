package tiketwahana;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TiketWahana extends Application {

    private TamanBermain tamanCeria;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private String petugasAktif = "Petugas Loket";
    private DashboardController dashboardController;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarTiket;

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

        // WindowEvent + Auto-save Serialization saat window ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            boolean yakinKeluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Tutup Aplikasi Taman Ceria",
                    "Simpan data sebelum menutup aplikasi?"
            );
            if (!yakinKeluar) {
                event.consume();
            } else {
                tamanCeria.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            }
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
                petugasAktif = user;
                sceneDashboard = buatSceneDashboard();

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

    // SCENE 2: DASHBOARD UTAMA (Dimuat dari DashboardView.fxml + DashboardController)
    private Scene buatSceneDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/tiketwahana/DashboardView.fxml"));
            Parent root = loader.load();

            dashboardController = loader.getController();
            dashboardController.initData(tamanCeria, petugasAktif, () -> {
                primaryStage.setTitle("Taman Ceria - Login Petugas");
                primaryStage.setScene(sceneLogin);
                primaryStage.setResizable(false);
                primaryStage.setMinWidth(420);
                primaryStage.setMinHeight(320);
                primaryStage.setWidth(420);
                primaryStage.setHeight(330);
                primaryStage.centerOnScreen();
            });

            return new Scene(root, 980, 660);
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Gagal Memuat FXML",
                    "Error FXMLLoader",
                    "Tidak dapat memuat DashboardView.fxml: " + e.getMessage()
            );
            return sceneLogin;
        }
    }

    private void perbaruiTampilanTiket() {
        if (taDaftarTiket != null) {
            taDaftarTiket.setText(tamanCeria.getSemuaTiketTeks());
            taDaftarTiket.setStyle("-fx-font-family: 'Consolas', 'Monospaced', monospace; -fx-font-size: 12px;");
        }
        if (lblStatistik != null) {
            lblStatistik.setText(
                    "Nama: " + tamanCeria.getNamaTaman() + "\n"
                    + "Total Tiket : " + tamanCeria.getJumlahTiket() + "\n"
                    + "Pengunjung  : " + tamanCeria.getJumlahPengunjung()
            );
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}