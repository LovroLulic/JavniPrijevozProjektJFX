package org.javniprijevoz.jpjfx.app;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.javniprijevoz.jpjfx.entities.CijenaKarte;
import org.javniprijevoz.jpjfx.services.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.math.BigDecimal;

public class Main extends Application {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private static VozilaManager vozilaManager;
    private static RuteManager ruteManager;
    private static KorisnikManager korisnikManager;
    private static CijenaKarte cjenik;

    @Override
    public void start(Stage primaryStage) {
        try {
            log.info("Pokrećem aplikaciju Praćenje Javnog Prijevoza...");

            initializeManagers();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/javniprijevoz/jpjfx/login.fxml"));            Parent root = loader.load();

            Scene scene = new Scene(root);

            primaryStage.setOnCloseRequest(event -> {
                log.info("Closing application via window close button...");
                // This triggers the stop() method automatically
                Platform.exit();
            });

            primaryStage.setTitle("Praćenje Javnog Prijevoza - Prijava");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

            log.info("Aplikacija pokrenuta");

        } catch (Exception e) {
            log.error("Greška pri pokretanju: {}", e.getMessage(), e);
            showErrorDialog("Kritična greška", "Aplikacija se ne može pokrenuti.");
        }
    }

    private void initializeManagers() {
        vozilaManager = new VozilaManager();
        ruteManager = new RuteManager(vozilaManager);
        korisnikManager = new KorisnikManager();

        cjenik = new CijenaKarte(
                new BigDecimal("2.00"),
                new BigDecimal("1.00"),
                new BigDecimal("1.5"),
                new BigDecimal("4.5"),
                new BigDecimal("2.5"),
                new BigDecimal("3")
        );

        loadInitialData();
    }

    private void loadInitialData() {
        try {
            vozilaManager.ucitajSvaVozila();
            ruteManager.ucitajRute();

            // FIX: Add defaults if the manager is empty, regardless of file existence
            if (vozilaManager.getSvaVozila().isEmpty()) {
                log.info("No vehicles found, adding defaults...");
                vozilaManager.dodajPocetnaVozila();
                vozilaManager.spremiVozila();
            }
            else{
                log.info("Loaded {} vehicles", vozilaManager.getSvaVozila().size());
            }

            if (ruteManager.getSveRute().isEmpty()) {
                log.info("No routes found, adding defaults...");
                ruteManager.dodajPocetneRute(cjenik);
                ruteManager.spremiRute();
            }
            else{
                log.info("Loaded {} routes", ruteManager.getSveRute().size());
            }

        } catch (Exception e) {
            log.error("Greška pri učitavanju podataka: {}", e.getMessage());
        }
    }

    private void showErrorDialog(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static VozilaManager getVozilaManager() {
        return vozilaManager;
    }

    public static RuteManager getRuteManager() {
        return ruteManager;
    }

    public static KorisnikManager getKorisnikManager() {
        return korisnikManager;
    }

    public static CijenaKarte getCjenik() {
        return cjenik;
    }

    @Override
    public void stop() {
        log.info("Zatvaranje aplikacije...");
        try {
            if (vozilaManager != null) {
                vozilaManager.spremiVozila();
            }
            if (ruteManager != null) {
                ruteManager.spremiRute();
            }
        } catch (Exception e) {
            log.error("Kritična greška pri završnom spremanju: {}", e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}