package org.javniprijevoz.jpjfx.services;


import org.javniprijevoz.jpjfx.entities.*;
import java.util.*;
import java.util.stream.Collectors;

public class VozilaManager {
    private List<Vehicle> svaVozila = new ArrayList<>();
    private Map<String, Vehicle> vozilaPoRegistraciji = new HashMap<>();
    private static final String FILE_PATH="vozila.json";

    public void dodajPocetnaVozila() {
        // Check if these vehicles already exist before adding
        if (!postojiVozilo("ZG19055A")) {
            dodajVozilo(new Tramvaj("ZG19055A", "Plava", 2019));
        }
        if (!postojiVozilo("ZG23045B")) {
            dodajVozilo(new Bus("ZG23045B", "Plava", 2012));
        }
        if (!postojiVozilo("ZG01045C")) {
            dodajVozilo(new Tramvaj("ZG01045C", "Bijela", 2023));
        }
        if (!postojiVozilo("ZG01045D")) {
            dodajVozilo(new Bus("ZG01045D", "Bijela", 2023));
        }
        if (!postojiVozilo("ZG01045E")) {
            dodajVozilo(new Bus("ZG01045E", "Zelena", 2023));
        }
        if (!postojiVozilo("ZG01045F")) {
            dodajVozilo(new Tramvaj("ZG01045F", "Roza", 2023));
        }
        if (!postojiVozilo("ZG01045G")) {
            dodajVozilo(new Bus("ZG01045G", "Crvena", 2023));
        }
    }

    private boolean postojiVozilo(String registracija) {
        return vozilaPoRegistraciji.containsKey(registracija.toUpperCase()) ||
                svaVozila.stream().anyMatch(v -> v.getRegistration().equalsIgnoreCase(registracija));
    }

    public void ucitajSvaVozila(){
        this.svaVozila=JsonService.ucitajIzJsona(FILE_PATH,Vehicle.class);
        svaVozila.forEach(v->vozilaPoRegistraciji.put(v.getRegistration().toUpperCase(),v));

    }

    public void osvjeziPodatke(List<Vehicle> noviPodaci) {
        this.svaVozila = noviPodaci;
        this.vozilaPoRegistraciji.clear();
        for (Vehicle v : svaVozila) {
            vozilaPoRegistraciji.put(v.getRegistration().toUpperCase(), v);
        }

        JsonService.spremiUJson(FILE_PATH, svaVozila);
    }

    public void spremiVozila() {
        try {
            JsonService.spremiUJson(FILE_PATH, svaVozila);
        } catch (Exception e) {
            System.err.println("Greška pri spremanju vozila: " + e.getMessage());
        }
    }

    public void dodajVozilo(Vehicle vozilo) {
        svaVozila.add(vozilo);
        vozilaPoRegistraciji.put(vozilo.getRegistration().toUpperCase(), vozilo);
        spremiVozila();
    }

    public Optional<Vehicle> nadjiVozilo(String registracija) {
        return Optional.ofNullable(vozilaPoRegistraciji.get(registracija.toUpperCase()));
    }

    public boolean voziloPostoji(String registracija) {
        return vozilaPoRegistraciji.containsKey(registracija.toUpperCase());
    }

    public void ispisiSvaVozila() {
        System.out.println("=== SVA VOZILA ===");
        svaVozila.forEach(Vehicle::ispis);
    }

    public void ispisiElektricnaVozila() {
        System.out.println("=== ELEKTRIČNA VOZILA ===");
        svaVozila.stream()
                .filter(vozilo -> vozilo instanceof Elektricni)
                .filter(vozilo -> ((Elektricni) vozilo).jeElektricni())
                .forEach(Vehicle::ispis);
    }

    public Optional<Vehicle> getNajnovijeVozilo() {
        return svaVozila.stream()
                .max(Comparator.comparing(Vehicle::getYear));
    }

    public Optional<Vehicle> getNajstarijeVozilo() {
        return svaVozila.stream()
                .min(Comparator.comparing(Vehicle::getYear));
    }

    public List<Vehicle> getSvaVozila() {
        return svaVozila;
    }
}
