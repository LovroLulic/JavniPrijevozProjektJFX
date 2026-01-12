package org.javniprijevoz.jpjfx.services;

import org.javniprijevoz.jpjfx.entities.User;
import org.javniprijevoz.jpjfx.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KorisnikManager {
    private static final String FILE_PATH = "korisnici.json";
    private List<User> korisnici = new ArrayList<>();

    public KorisnikManager() {
        ucitajKorisnike();
        if (korisnici.isEmpty()) {
            dodajPocetneKorisnike();
        }
    }

    private void ucitajKorisnike() {
        try {
            List<User> ucitaniKorisnici = JsonService.ucitajIzJsona(FILE_PATH, User.class);
            if (ucitaniKorisnici != null) {
                this.korisnici = ucitaniKorisnici;
            }
        } catch (Exception e) {
            System.err.println("Greška pri učitavanju korisnika: " + e.getMessage());
            this.korisnici = new ArrayList<>();
        }
    }

    private void dodajPocetneKorisnike() {
        // Dodaj hardkodirane korisnike
        korisnici.add(new User("Lovro Lulic", 25, "llulic", "llulic@tvz.com"));
        korisnici.add(new User("Marko Marković", 30, "marko", "marko.markovic@email.com"));
        korisnici.add(new User("Ana Anić", 28, "ana", "ana.anic@email.com"));
        korisnici.add(new User("Ivan Ivić", 35, "ivan", "ivan.ivic@email.com"));
        korisnici.add(new User("Petra Petrović", 22, "petra", "petra.petrovic@email.com"));

        spremiKorisnike();
    }

    private void spremiKorisnike() {
        try {
            JsonService.spremiUJson(FILE_PATH, korisnici);
        } catch (Exception e) {
            System.err.println("Greška pri spremanju korisnika: " + e.getMessage());
        }
    }

    /**
     * Prijava korisnika za JavaFX (bez Scanner-a)
     */
    public User login(String username, String email) {
        if (ValidationUtils.isNullOrEmpty(username) || ValidationUtils.isNullOrEmpty(email)) {
            return null;
        }

        return korisnici.stream()
                .filter(u -> u.getNameID().equalsIgnoreCase(username.trim()))
                .filter(u -> u.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Prijava korisnika za konzolnu verziju (sa Scanner-om)
     * Ovo možete zadržati za backward compatibility
     */
    public User login(java.util.Scanner scanner) {
        System.out.println("=== PRIJAVA ===");

        System.out.print("Unesite username: ");
        String username = unosUsername(scanner);

        System.out.print("Unesite email: ");
        String email = unosEmail(scanner);

        // Pronađi korisnika
        return korisnici.stream()
                .filter(u -> u.getNameID().equalsIgnoreCase(username))
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    /**
     * Provjera admin privilegija (bez Scanner-a)
     */
    public boolean jeAdmin(User korisnik) {
        if (korisnik == null) return false;
        return "llulic".equalsIgnoreCase(korisnik.getNameID());
    }

    /**
     * Provjera admin lozinke (za dodatnu sigurnost)
     */
    public boolean provjeriAdminLozinku(String lozinka) {
        return "admin123".equals(lozinka);
    }

    /**
     * Provjera da li korisnik ima admin ovlasti sa lozinkom
     */
    public boolean jeAdmin(User korisnik, String lozinka) {
        if (!jeAdmin(korisnik)) {
            return false;
        }
        return provjeriAdminLozinku(lozinka);
    }

    /**
     * Metoda za konzolnu verziju (zadržana za backward compatibility)
     */
    public boolean jeAdmin(User korisnik, java.util.Scanner scanner) {
        if (!jeAdmin(korisnik)) {
            System.out.println("Nemate admin ovlasti!");
            return false;
        }

        System.out.print("Unesite admin lozinku: ");
        String lozinka = scanner.nextLine();

        if (!provjeriAdminLozinku(lozinka)) {
            System.out.println("Kriva lozinka!");
            return false;
        }

        System.out.println("Admin prijava uspješna!");
        return true;
    }

    // GETTERI
    public List<User> getKorisnici() {
        return new ArrayList<>(korisnici);
    }

    // POMOĆNE METODE (originalne iz vašeg koda)
    private String unosUsername(java.util.Scanner scanner) {
        while (true) {
            String username = scanner.nextLine().trim();
            if (username.isEmpty()) {
                System.out.print("Username ne smije biti prazan. Pokušajte ponovo: ");
            } else {
                return username;
            }
        }
    }

    private String unosEmail(java.util.Scanner scanner) {
        while (true) {
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.print("Email ne smije biti prazan. Pokušajte ponovo: ");
            } else if (!email.contains("@")) {
                System.out.print("Email mora sadržavati @. Pokušajte ponovo: ");
            } else {
                return email;
            }
        }
    }

    private String unosImePrezime(java.util.Scanner scanner) {
        while (true) {
            String ime = scanner.nextLine().trim();
            if (ime.isEmpty()) {
                System.out.print("Ime ne smije biti prazno. Pokušajte ponovo: ");
            } else if (ime.split(" ").length < 2) {
                System.out.print("Unesite i ime i prezime. Pokušajte ponovo: ");
            } else {
                return ime;
            }
        }
    }

    private int unosGodine(java.util.Scanner scanner) {
        while (true) {
            try {
                int godine = scanner.nextInt();
                scanner.nextLine();
                if (godine < 10 || godine > 100) {
                    System.out.print("Godine moraju biti između 10 i 100. Pokušajte ponovo: ");
                } else {
                    return godine;
                }
            } catch (java.util.InputMismatchException e) {
                System.out.print("Morate unijeti broj. Pokušajte ponovo: ");
                scanner.nextLine();
            }
        }
    }
}