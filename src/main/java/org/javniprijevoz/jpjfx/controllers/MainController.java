package org.javniprijevoz.jpjfx.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.javniprijevoz.jpjfx.app.Main;
import org.javniprijevoz.jpjfx.entities.Route;
import org.javniprijevoz.jpjfx.entities.User;
import org.javniprijevoz.jpjfx.entities.Vehicle;
import org.javniprijevoz.jpjfx.services.BackupData;
import org.javniprijevoz.jpjfx.services.RuteManager;
import org.javniprijevoz.jpjfx.services.SerializationService;
import org.javniprijevoz.jpjfx.utils.DialogUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TabPane mainTabPane;
    @FXML private Label statusLabel;
    @FXML private Label userLabel;
    @FXML private Label vehicleCountLabel;
    @FXML private Label routeCountLabel;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        userLabel.setText("Korisnik: " + user.getName());
        updateStatus("Prijavljeni ste kao: " + user.getName());
    }

    @FXML
    private void initialize() {
        updateStatus("Spremno");
        refreshStats();

    }

    private void refreshStats() {
        int brojVozila = Main.getVozilaManager().getSvaVozila().size();
        int brojRuta = Main.getRuteManager().getSveRute().size();

        Platform.runLater(() -> {
            vehicleCountLabel.setText("Broj vozila: " + brojVozila);
            routeCountLabel.setText("Broj ruta: " + brojRuta);
        });
    }
    // ========== SEARCH METHODS ==========

    @FXML
    private void searchByRegistration() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Pretraga po registraciji");
        dialog.setHeaderText("Unesite registraciju vozila:");
        dialog.setContentText("Registracija:");

        dialog.showAndWait().ifPresent(reg -> {
            if (reg.trim().isEmpty()) {
                DialogUtils.showErrorDialog("Neispravan unos", "Unesite registraciju");
                return;
            }

            List<Route> results = Main.getRuteManager().nadjiRutePoRegistraciji(reg);
            showSearchResults("Rute za registraciju: " + reg, results);
        });
    }

    @FXML
    private void searchByStation() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Pretraga po stanici");
        dialog.setHeaderText("Unesite naziv stanice:");
        dialog.setContentText("Stanica:");

        dialog.showAndWait().ifPresent(station -> {
            if (station.trim().isEmpty()) {
                DialogUtils.showErrorDialog("Neispravan unos", "Unesite naziv stanice");
                return;
            }

            List<Route> results = Main.getRuteManager().nadjiRutePoStanici(station);
            showSearchResults("Rute za stanicu: " + station, results);
        });
    }

    @FXML
    private void showAllRoutes() {
        List<Route> results = Main.getRuteManager().getSveRute();
        showSearchResults("Sve rute", results);
    }

    @FXML
    private void showAllVehicles() {
        List<Vehicle> results = Main.getVozilaManager().getSvaVozila();
        showVehicleResults("Sva vozila", results);
    }

    @FXML
    private void showElectricVehicles() {
        List<Vehicle> results = Main.getVozilaManager().getSvaVozila().stream()
                .filter(v -> v instanceof org.javniprijevoz.jpjfx.entities.Elektricni)
                .filter(v -> ((org.javniprijevoz.jpjfx.entities.Elektricni) v).jeElektricni())
                .toList();
        showVehicleResults("Električna vozila", results);
    }

    @FXML
    private void showVehicleAvailability() {
        StringBuilder report = new StringBuilder("=== DOSTUPNOST VOZILA ===\n\n");
        List<Vehicle> svaVozila = Main.getVozilaManager().getSvaVozila();
        List<Route> sveRute = Main.getRuteManager().getSveRute();

        for (Vehicle v : svaVozila) {
            boolean isUsed = sveRute.stream()
                    .anyMatch(ruta -> ruta.getVehicle().getRegistration().trim()
                            .equalsIgnoreCase(v.getRegistration().trim()));

            report.append(v.getRegistration())
                    .append(" (").append(v.getType()).append(")")
                    .append(isUsed ? " - ❌ NEDOSTUPAN (Na ruti)\n" : " - ✅ DOSTUPAN\n");
        }

        DialogUtils.showInfoDialog("Dostupnost vozila", report.toString());
    }

    // ========== REPORTS ==========

    @FXML
    private void showShortestRoute() {
        Main.getRuteManager().getNajkracaRuta().ifPresentOrElse(
                route -> {
                    DialogUtils.showInfoDialog("Najkraća ruta",
                            "Polazište: " + route.getStartStation() + "\n" +
                                    "Odredište: " + route.getEndStation() + "\n" +
                                    "Udaljenost: " + route.getDistance() + " km\n" +
                                    "Vozilo: " + route.getVehicleRegistration());
                },
                () -> DialogUtils.showInfoDialog("Najkraća ruta", "Nema dostupnih ruta")
        );
    }

    @FXML
    private void showLongestRoute() {
        Main.getRuteManager().getNajduzaRuta().ifPresentOrElse(
                route -> {
                    DialogUtils.showInfoDialog("Najduža ruta",
                            "Polazište: " + route.getStartStation() + "\n" +
                                    "Odredište: " + route.getEndStation() + "\n" +
                                    "Udaljenost: " + route.getDistance() + " km\n" +
                                    "Vozilo: " + route.getVehicleRegistration());
                },
                () -> DialogUtils.showInfoDialog("Najduža ruta", "Nema dostupnih ruta")
        );
    }

    @FXML
    private void showNewestVehicle() {
        Main.getVozilaManager().getNajnovijeVozilo().ifPresentOrElse(
                vehicle -> {
                    DialogUtils.showInfoDialog("Najnovije vozilo",
                            "Registracija: " + vehicle.getRegistration() + "\n" +
                                    "Tip: " + vehicle.getVehicleType() + "\n" +
                                    "Boja: " + vehicle.getColor() + "\n" +
                                    "Godina: " + vehicle.getYear());
                },
                () -> DialogUtils.showInfoDialog("Najnovije vozilo", "Nema dostupnih vozila")
        );
    }

    @FXML
    private void showOldestVehicle() {
        Main.getVozilaManager().getNajstarijeVozilo().ifPresentOrElse(
                vehicle -> {
                    DialogUtils.showInfoDialog("Najstarije vozilo",
                            "Registracija: " + vehicle.getRegistration() + "\n" +
                                    "Tip: " + vehicle.getVehicleType() + "\n" +
                                    "Boja: " + vehicle.getColor() + "\n" +
                                    "Godina: " + vehicle.getYear());
                },
                () -> DialogUtils.showInfoDialog("Najstarije vozilo", "Nema dostupnih vozila")
        );
    }

    // ========== DATA ENTRY ==========

    @FXML
    private void addNewVehicle() {
        if (!isAdminUser()) {
            DialogUtils.showErrorDialog("Zabranjen pristup", "Samo administratori mogu dodavati vozila");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/javniprijevoz/jpjfx/vehicle_form.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Dodavanje novog vozila");
            stage.setScene(new Scene(root, 400, 350));
            stage.showAndWait();

            updateStatus("Novo vozilo dodano");

        } catch (IOException e) {
            DialogUtils.showErrorDialog("Greška", "Ne mogu učitati formu: " + e.getMessage());
        }
        refreshStats();
    }

    @FXML
    private void addNewRoute() {
        if (!isAdminUser()) {
            DialogUtils.showErrorDialog("Zabranjen pristup", "Samo administratori mogu dodavati rute");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/javniprijevoz/jpjfx/route_form.fxml"));            Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Dodavanje nove rute");
            stage.setScene(new Scene(root, 500, 450));
            stage.showAndWait();

            updateStatus("Nova ruta dodana");

        } catch (IOException e) {
            DialogUtils.showErrorDialog("Greška", "Ne mogu učitati formu: " + e.getMessage());
        }
        refreshStats();
    }

    // ========== BACKUP ==========

    @FXML
    private void createBackup() {
        boolean confirm = DialogUtils.showConfirmationDialog("Kreiranje backup-a",
                "Želite li kreirati sigurnosnu kopiju?");

        if (confirm) {
            try {
                BackupData backupData = new BackupData(
                        Main.getRuteManager().getSveRute(),
                        Main.getVozilaManager().getSvaVozila()
                );

                SerializationService.kreirajBackup(backupData);
                DialogUtils.showInfoDialog("Backup", "Sigurnosna kopija kreirana!");
                updateStatus("Backup kreiran");

            } catch (Exception e) {
                DialogUtils.showErrorDialog("Greška", "Ne mogu kreirati backup: " + e.getMessage());
            }
        }
    }

    @FXML
    private void restoreFromBackup() {
        boolean confirm = DialogUtils.showConfirmationDialog("Vraćanje iz backup-a",
                "OVO ĆE PREPISATI SVE PODATKE!\nŽelite li nastaviti?");

        if (confirm) {
            try {
                BackupData restoredData = SerializationService.ucitajBackup();
                if (restoredData != null) {
                    Main.getVozilaManager().osvjeziPodatke(restoredData.getVehicles());
                    Main.getRuteManager().osvjeziPodatke(restoredData.getRoutes());

                    // MANDATORY: Save the restored memory data back to JSON files immediately
                    Main.getVozilaManager().spremiVozila();
                    Main.getRuteManager().spremiRute();

                    DialogUtils.showInfoDialog("Vraćanje", "Podaci vraćeni i spremljeni!");
                }else {
                    DialogUtils.showErrorDialog("Greška", "Backup datoteka nije pronađena");
                }
            } catch (Exception e) {
                DialogUtils.showErrorDialog("Greška", "Ne mogu vratiti podatke: " + e.getMessage());
            }
        }
        refreshStats();
    }

    @FXML
    private void exitApplication() {
        boolean confirm = DialogUtils.showConfirmationDialog("Izlaz",
                "Želite li izaći iz programa?");

        if (confirm) {
            Platform.exit();
        }
    }

    @FXML
    private void showAbout() {
        DialogUtils.showInfoDialog("O programu",
                "Praćenje Javnog Prijevoza v1.0\n" +
                        "JavaFX aplikacija\n" +
                        "2026 Lovro Lulic");
    }

    // ========== HELPER METHODS ==========

    private void showSearchResults(String title, List<Route> routes) {
        if (routes.isEmpty()) {
            DialogUtils.showInfoDialog("Nema rezultata", "Nema ruta koje odgovaraju kriteriju");
            return;
        }

        openResultsTab(title, routes, "route");
    }

    private void showVehicleResults(String title, List<Vehicle> vehicles) {
        if (vehicles.isEmpty()) {
            DialogUtils.showInfoDialog("Nema rezultata", "Nema vozila koja odgovaraju kriteriju");
            return;
        }

        openResultsTab(title, vehicles, "vehicle");
    }

    private void openResultsTab(String title, List<?> items, String type) {
        try {
            Tab tab = new Tab(title);
            tab.setClosable(true);

            TableView<?> tableView = new TableView<>();

            if ("route".equals(type)) {
                setupRouteTable((TableView<Route>) tableView, (List<Route>) items);
            } else {
                setupVehicleTable((TableView<Vehicle>) tableView, (List<Vehicle>) items);
            }

            tab.setContent(tableView);
            mainTabPane.getTabs().add(tab);
            mainTabPane.getSelectionModel().select(tab);

            updateStatus("Prikazano " + items.size() + " stavki");

        } catch (Exception e) {
            DialogUtils.showErrorDialog("Greška", "Ne mogu prikazati rezultate: " + e.getMessage());
        }
    }

    private void setupRouteTable(TableView<Route> table, List<Route> routes) {
        table.setItems(FXCollections.observableArrayList(routes));

        TableColumn<Route, String> colStart = new TableColumn<>("Polazište");
        colStart.setCellValueFactory(new PropertyValueFactory<>("startStation"));
        colStart.setPrefWidth(150);

        TableColumn<Route, String> colEnd = new TableColumn<>("Odredište");
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endStation"));
        colEnd.setPrefWidth(150);

        TableColumn<Route, Double> colDistance = new TableColumn<>("Udaljenost (km)");
        colDistance.setCellValueFactory(new PropertyValueFactory<>("distance"));
        colDistance.setPrefWidth(100);

        TableColumn<Route, String> colVehicle = new TableColumn<>("Vozilo");
        colVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleRegistration"));
        colVehicle.setPrefWidth(100);

        TableColumn<Route, String> colDate = new TableColumn<>("Datum");
        colDate.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        colDate.setPrefWidth(100);

        table.getColumns().addAll(colStart, colEnd, colDistance, colVehicle, colDate);
    }

    private void setupVehicleTable(TableView<Vehicle> table, List<Vehicle> vehicles) {
        table.setItems(FXCollections.observableArrayList(vehicles));

        TableColumn<Vehicle, String> colReg = new TableColumn<>("Registracija");
        colReg.setCellValueFactory(new PropertyValueFactory<>("registration"));
        colReg.setPrefWidth(100);

        TableColumn<Vehicle, String> colType = new TableColumn<>("Tip");
        colType.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        colType.setPrefWidth(100);

        TableColumn<Vehicle, String> colColor = new TableColumn<>("Boja");
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colColor.setPrefWidth(100);

        TableColumn<Vehicle, Integer> colYear = new TableColumn<>("Godina");
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colYear.setPrefWidth(80);

        TableColumn<Vehicle, Boolean> colAvailable = new TableColumn<>("Dostupno");
        colAvailable.setCellValueFactory(new PropertyValueFactory<>("available"));
        colAvailable.setPrefWidth(80);

        table.getColumns().addAll(colReg, colType, colColor, colYear, colAvailable);
    }

    private boolean isAdminUser() {
        return currentUser != null && "llulic".equals(currentUser.getNameID());
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
}