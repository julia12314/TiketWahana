package tiketwahana;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import tiketwahana.controller.DashboardController;
import tiketwahana.controller.LoginController;
import tiketwahana.model.TamanBermain;
import tiketwahana.view.DialogHelper;

import java.io.IOException;
import java.net.URL;

/**
 * Kelas utama JavaFX yang mengatur siklus hidup aplikasi,
 * pemuatan FXML non-statis, serta Dependency Injection model ke controller.
 */
public class TiketWahana extends Application {

    private static final String FILE_DATA_DEFAULT = "data_taman_ceria.dat";
    private static final String FXML_LOGIN = "/fxml/LoginView.fxml";
    private static final String FXML_DASHBOARD = "/tiketwahana/DashboardView.fxml";

    private Stage primaryStage;
    private TamanBermain tamanCeria;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        try {
            this.tamanCeria = TamanBermain.muatDataDariFile(FILE_DATA_DEFAULT);
        } catch (Exception e) {
            this.tamanCeria = new TamanBermain("Taman Ceria");
        }
        this.tamanCeria.bukaTamanBermain();

        tampilkanSceneLogin();
        this.primaryStage.show();
    }

    /**
     * Memuat dan menampilkan halaman login petugas.
     */
    public void tampilkanSceneLogin() {
        try {
            URL fxmlUrl = getClass().getResource(FXML_LOGIN);
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setModel(tamanCeria);
            controller.setOnLoginSukses(this::tampilkanSceneDashboard);

            primaryStage.setTitle("Taman Ceria - Login Petugas");
            primaryStage.setScene(new Scene(root));
     
  
         } catch (IOException ex) {
    DialogHelper.tampilkanAlert(
            AlertType.ERROR,
            "Error FXML",
            null,
            "Gagal memuat " + FXML_LOGIN + ": " + ex.getMessage()
    );
}
    }

    /**
     * Memuat dan menampilkan halaman utama dashboard setelah login berhasil.
     *
     * @param namaPetugas username petugas yang berhasil login
     */
    public void tampilkanSceneDashboard(String namaPetugas) {
        try {
            URL fxmlUrl = getClass().getResource(FXML_DASHBOARD);
            if (fxmlUrl == null) {
                fxmlUrl = getClass().getResource("/fxml/DashboardView.fxml");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setModel(tamanCeria);
            controller.setNamaPetugas(namaPetugas);
            controller.setOnLogout(this::tampilkanSceneLogin);

            primaryStage.setTitle("Taman Ceria - Dashboard Utama");
            primaryStage.setScene(new Scene(root));
        } catch (IOException ex) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR, 
                    "Error FXML",
                    null,
                    "Gagal memuat DashboardView.fxml: " + ex.getMessage());
        }
    }

    @Override
    public void stop() {
        if (tamanCeria != null) {
            try {
                tamanCeria.simpanDataKeFile(FILE_DATA_DEFAULT);
            } catch (IOException ignored) {
                // Abaikan jika gagal menyimpan saat keluar
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}