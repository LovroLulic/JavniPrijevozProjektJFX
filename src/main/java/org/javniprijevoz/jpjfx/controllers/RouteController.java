package org.javniprijevoz.jpjfx.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.javniprijevoz.jpjfx.app.Main;
import org.javniprijevoz.jpjfx.entities.Route;
import org.javniprijevoz.jpjfx.entities.Vehicle;
import org.javniprijevoz.jpjfx.utils.DialogUtils;
import org.javniprijevoz.jpjfx.utils.ValidationUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class RouteController {

    @FXML private TextField startStationField;
    @FXML private TextField endStationField;
    @FXML private TextField distanceField;
    @FXML private ComboBox<String> vehicleComboBox;
    @FXML private TextField dateField;
    @FXML private TextField timeField;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label errorLabel;

    private ObservableList<String> vehiclesList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupComponents();
        loadVehicles();
        setupEventHandlers();
    }

    private void setupComponents() {
        errorLabel.setVisible(false);
        dateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        timeField.setText("12:00");
    }

    private void loadVehicles() {
        List<Vehicle> allVehicles = Main.getVozilaManager().getSvaVozila();
        vehiclesList.clear();

        allVehicles.forEach(v -> vehiclesList.add(
                v.getRegistration() + " (" + v.getVehicleType() + ")"
        ));

        vehicleComboBox.setItems(vehiclesList);
        if (!vehiclesList.isEmpty()) {
            vehicleComboBox.setValue(vehiclesList.get(0));
        }
    }

    private void setupEventHandlers() {
        startStationField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        endStationField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        distanceField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        dateField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
        timeField.textProperty().addListener((obs, oldVal, newVal) -> clearError());
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        try {
            // Parsiranje podataka
            String startStation = startStationField.getText().trim();
            String endStation = endStationField.getText().trim();
            BigDecimal distance = new BigDecimal(distanceField.getText().trim());
            LocalDate date = LocalDate.parse(dateField.getText().trim(),
                    DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            String time = timeField.getText().trim();

            // Dobivanje odabranog vozila
            String selectedVehicle = vehicleComboBox.getValue();
            if (selectedVehicle == null) {
                showError("Morate odabrati vozilo!");
                return;
            }

            String registration = selectedVehicle.split(" ")[0];
            Vehicle vehicle = Main.getVozilaManager().nadjiVozilo(registration)
                    .orElse(null);

            if (vehicle == null) {
                showError("Odabrano vozilo nije pronađeno!");
                return;
            }

            if (!vehicle.isAvailable()) {
                showError("Vozilo s registracijom " + registration + " je već na ruti!");
                return;
            }

            // Kreiranje nove rute
            Route newRoute = Route.builder(vehicle, date)
                    .time(time)
                    .pocetnastanica(startStation)
                    .krajnastanica(endStation)
                    .kilometers(distance)
                    .cjenik(Main.getCjenik())
                    .build();

            // Dodavanje rute
            // Dodavanje rute u listu
            Main.getRuteManager().getSveRute().add(newRoute);
            Main.getRuteManager().spremiRute();

// POZIV ZA SPREMANJE U DATOTEKU (ključno!)
            Main.getRuteManager().spremiRute();

            DialogUtils.showInfoDialog("Uspjeh", "Ruta uspješno dodana!");
            closeWindow();

        } catch (Exception e) {
            DialogUtils.showErrorDialog("Greška",
                    "Nije moguće dodati rutu: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private boolean validateInput() {
        String startStation = startStationField.getText().trim();
        String endStation = endStationField.getText().trim();
        String distanceStr = distanceField.getText().trim();
        String dateStr = dateField.getText().trim();
        String timeStr = timeField.getText().trim();

        // Validacija polazišta
        if (ValidationUtils.isNullOrEmpty(startStation)) {
            showError("Polazište ne smije biti prazno!");
            return false;
        }

        if (!ValidationUtils.isValidStationName(startStation)) {
            showError("Polazište mora imati najmanje 2 znaka i smije sadržavati samo slova!");
            return false;
        }

        // Validacija odredišta
        if (ValidationUtils.isNullOrEmpty(endStation)) {
            showError("Odredište ne smije biti prazno!");
            return false;
        }

        if (!ValidationUtils.isValidStationName(endStation)) {
            showError("Odredište mora imati najmanje 2 znaka i smije sadržavati samo slova!");
            return false;
        }

        // Provjera da li su polazište i odredište isti
        if (startStation.equalsIgnoreCase(endStation)) {
            showError("Polazište i odredište ne smiju biti isti!");
            return false;
        }

        // Validacija udaljenosti
        if (!ValidationUtils.isValidBigDecimal(distanceStr)) {
            showError("Udaljenost mora biti broj!");
            return false;
        }

        if (!ValidationUtils.isPositiveNumber(distanceStr)) {
            showError("Udaljenost mora biti pozitivan broj!");
            return false;
        }

        // Validacija datuma
        if (!ValidationUtils.isValidDate(dateStr)) {
            showError("Datum mora biti u formatu dd.MM.yyyy!");
            return false;
        }

        // Validacija vremena
        if (!ValidationUtils.isValidTime(timeStr)) {
            showError("Vrijeme mora biti u formatu HH:mm!");
            return false;
        }

        // Validacija vozila
        if (vehicleComboBox.getValue() == null) {
            showError("Morate odabrati vozilo!");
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
        Stage stage = (Stage) startStationField.getScene().getWindow();
        stage.close();
    }
}