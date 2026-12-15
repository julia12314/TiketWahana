/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tiketwahana.controller;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import tiketwahana.model.TamanBermain;

import java.util.function.Consumer;
/**
 *
 * @author USER
 */
public class LoginController {


    private static final String USERNAME_PETUGAS = "admin";
    private static final String PASSWORD_PETUGAS = "1234";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblPesanLogin;

    private TamanBermain model;
    private Consumer<String> onLoginSukses;

    public void setModel(TamanBermain model) {
        this.model = model;
    }

    public void setOnLoginSukses(Consumer<String> onLoginSukses) {
        this.onLoginSukses = onLoginSukses;
    }

    @FXML
    private void handleMasuk() {
        prosesLogin();
    }

    @FXML
    private void handleResetLogin() {
        resetFormLogin();
    }

    @FXML
    private void handleKeyLogin(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesLogin();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            resetFormLogin();
        }
    }

    private void resetFormLogin() {
        tfUsername.clear();
        pfPassword.clear();
        lblPesanLogin.setText("");
    }

    private void prosesLogin() {
        String user = tfUsername.getText() == null ? "" : tfUsername.getText().trim();
        String pass = pfPassword.getText() == null ? "" : pfPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblPesanLogin.setText("Username dan password wajib diisi.");
            return;
        }
        if (USERNAME_PETUGAS.equals(user) && PASSWORD_PETUGAS.equals(pass)) {
            lblPesanLogin.setText("");
            if (model != null && onLoginSukses != null) {
                onLoginSukses.accept(user);
            }
        } else {
            lblPesanLogin.setText("Username atau password salah (gunakan admin / 1234).");
        }
    }
}