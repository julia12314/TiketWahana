package tiketwahana.view;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Optional;


public final class DialogHelper {

    private DialogHelper() {
    }

    public static void tampilkanAlert(AlertType type, String judul, String header, String konten) {
        Alert alert = new Alert(type);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(konten);
        alert.showAndWait();
    }

    public static boolean tampilkanKonfirmasi(String judul, String header, String konten) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(konten);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> tampilkanInputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal == null ? "" : nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    public static Optional<String> tampilkanPilihan(String judul, String header, String label,
                                                    String pilihanAwal, List<String> opsi) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(pilihanAwal, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}