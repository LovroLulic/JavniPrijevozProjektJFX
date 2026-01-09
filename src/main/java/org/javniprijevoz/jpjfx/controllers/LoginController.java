package org.javniprijevoz.jpjfx.controllers;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.javniprijevoz.jpjfx.app.Main;
import org.javniprijevoz.jpjfx.controllers.MainController;
import org.javniprijevoz.jpjfx.entities.User;
import org.javniprijevoz.jpjfx.utils.DialogUtils;
import org.javniprijevoz.jpjfx.utils.ValidationUtils;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);

        usernameField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> clearError());

        usernameField.setOnAction(e -> handleLogin());
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (ValidationUtils.isNullOrEmpty(username) || ValidationUtils.isNullOrEmpty(password)) {
            showError("Unesite korisničko ime i lozinku");
            return;
        }

        try {
            User user = Main.getKorisnikManager().login(username, password);

            if (user != null && username.equals("llulic") && password.equals("admin123")) {
                openMainDashboard(user);
            } else if (user != null) {
                openMainDashboard(user);
            } else {
                showError("Neispravni podaci za prijavu");
            }
        } catch (Exception e) {
            DialogUtils.showErrorDialog("Greška pri prijavi", e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }

    private void openMainDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/javniprijevoz/jpjfx/main_dash.fxml"));
            Parent root = loader.load();

            MainController controller = loader.getController();
            controller.setCurrentUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Praćenje Javnog Prijevoza - " + user.getName());
            stage.setMaximized(true);
            stage.centerOnScreen();

        } catch (IOException e) {
            DialogUtils.showErrorDialog("Greška", "Ne mogu učitati glavni panel.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
    }
}