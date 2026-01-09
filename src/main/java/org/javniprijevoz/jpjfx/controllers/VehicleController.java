package org.javniprijevoz.jpjfx.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.javniprijevoz.jpjfx.app.Main;
import org.javniprijevoz.jpjfx.entities.Bus;
import org.javniprijevoz.jpjfx.entities.Tramvaj;
import org.javniprijevoz.jpjfx.entities.Vehicle;
import org.javniprijevoz.jpjfx.utils.DialogUtils;
import org.javniprijevoz.jpjfx.utils.ValidationUtils;

public class VehicleController {

    @FXML private TextField registrationField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextField colorField;
    @FXML private TextField yearField;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        setupComboBox();
        setupValidation();
        setupEventHandlers();
    }

    private void setupComboBox() {
        typeComboBox.getItems().addAll("Bus", "Tramvaj");
        typeComboBox.setValue("Bus");
    }

    private void setupValidation() {
        errorLabel.setVisible(false);
    }

    private void setupEventHandlers() {
        registrationField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        colorField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        yearField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        try {
            String registration = registrationField.getText().trim().toUpperCase();
            String type = typeComboBox.getValue();
            String color = colorField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());

            // Provjeri postoji li već vozilo s tom registracijom
            if (Main.getVozilaManager().voziloPostoji(registration)) {
                showError("Vozilo s tom registracijom već postoji!");
                return;
            }

            // Kreiraj novo vozilo
            Vehicle newVehicle;
            if ("Bus".equalsIgnoreCase(type)) {
                newVehicle = new Bus(registration, color, year);
            } else {
                newVehicle = new Tramvaj(registration, color, year);
            }

            // Dodaj vozilo u manager
            Main.getVozilaManager().dodajVozilo(newVehicle);
            Main.getVozilaManager().spremiVozila();

            DialogUtils.showInfoDialog("Uspjeh", "Vozilo uspješno dodano!");
            closeWindow();

        } catch (NumberFormatException e) {
            showError("Godina mora biti valjani broj!");
        } catch (Exception e) {
            DialogUtils.showErrorDialog("Greška",
                    "Nije moguće dodati vozilo: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private boolean validateInput() {
        String registration = registrationField.getText().trim();
        String color = colorField.getText().trim();
        String yearStr = yearField.getText().trim();

        // Validacija registracije
        if (ValidationUtils.isNullOrEmpty(registration)) {
            showError("Registracija ne smije biti prazna!");
            return false;
        }

        if (!ValidationUtils.isValidRegistration(registration)) {
            showError("Registracija mora sadržavati samo velika slova i brojke (2-10 znakova)!");
            return false;
        }

        // Validacija boje
        if (ValidationUtils.isNullOrEmpty(color)) {
            showError("Boja ne smije biti prazna!");
            return false;
        }

        if (color.length() < 2) {
            showError("Boja mora imati najmanje 2 znaka!");
            return false;
        }

        // Validacija godine
        if (!ValidationUtils.isValidInteger(yearStr)) {
            showError("Godina mora biti broj!");
            return false;
        }

        if (!ValidationUtils.isValidYear(yearStr)) {
            int currentYear = java.time.LocalDate.now().getYear();
            showError("Godina mora biti između 1900 i " + currentYear + "!");
            return false;
        }

        return true;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
    }

    private void closeWindow() {
        Stage stage = (Stage) registrationField.getScene().getWindow();
        stage.close();
    }
}