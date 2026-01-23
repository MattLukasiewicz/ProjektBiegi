package com.biegi.facade;

import java.util.Scanner;

import com.biegi.external.AuthService;
import com.biegi.external.BazaDanych;
import com.biegi.external.SystemMailowy;
import com.biegi.external.SystemPlatnosci;
import com.biegi.model.FormularzZgloszeniowy;
import com.biegi.model.Wydarzenie;

public class ManagerRejestracji {

    private BazaDanych baza;
    private AuthService auth;
    private SystemPlatnosci systemPlatnosci;
    private SystemMailowy systemMailowy;
    private Scanner scanner = new Scanner(System.in); // Do symulacji decyzji usera

    public ManagerRejestracji(BazaDanych baza, AuthService auth, SystemPlatnosci platnosc, SystemMailowy mail) {
        this.baza = baza;
        this.auth = auth;
        this.systemPlatnosci = platnosc;
        this.systemMailowy = mail;
    }

    // --- GŁÓWNY PRZEPŁYW (Main Flow) ---
    public void procesRejestracjiNaWydarzenie() {
        System.out.println("\n=== START: Rejestracja zawodnika ===");

        // Krok 2: SYSTEM pobiera z bazy i wyświetla listę
        var wydarzenia = baza.pobierzWydarzenia();
        System.out.println("SYSTEM: Dostępne wydarzenia: " + wydarzenia.size() + " szt.");

        // Krok 3: Zawodnik wybiera konkretne wydarzenie (Symulacja: zawsze pierwsze)
        Wydarzenie wybraneWydarzenie = wydarzenia.get(0);
        System.out.println("ZAWODNIK: Wybieram wydarzenie: " + wybraneWydarzenie.nazwa + " (Cena: " + wybraneWydarzenie.cena + ")");

        // Krok 4: if Zawodnik jest zalogowany
        if (!auth.jestZalogowany()) {
            // Krok 5 / 5.1: Logowanie
            System.out.println("SYSTEM: Użytkownik niezalogowany. Przekierowanie do logowania...");
            auth.zalogujUzytkownika();
        }

        // Krok 6: SYSTEM wyświetla formularz
        System.out.println("SYSTEM: Wyświetlam formularz zgłoszeniowy.");
        FormularzZgloszeniowy formularz = new FormularzZgloszeniowy();

        // Krok 7: Zawodnik uzupełnia dane
        formularz.imie = "Jan";
        formularz.nazwisko = "Kowalski";
        System.out.println("ZAWODNIK: Formularz wypełniony i zatwierdzony.");

        // Krok 8: Walidacja
        if (formularz.imie == null || formularz.imie.isEmpty()) {
            System.out.println("SYSTEM: Błąd walidacji!");
            return;
        }

        // Krok 9: Podsumowanie kosztów
        System.out.println("SYSTEM: Do zapłaty: " + wybraneWydarzenie.cena + " PLN. Wybierz metodę płatności.");

        // Krok 10, 11, 12 + EXTENSION POINT: Opłacenie wpisowego
        boolean czyOplacono = obslugaPlatnosciOnline(wybraneWydarzenie.cena);

        if (czyOplacono) {
            // Krok 11 & 13: Zapis zgłoszenia
            baza.zapiszZgloszenie(formularz, 1);
            System.out.println("SYSTEM: Zgłoszenie zapisane w bazie.");

            // Krok 14 + EXTENSION POINT: Wysłanie potwierdzenia
            wyslaniePotwierdzenia();

            // Krok 15: Komunikat końcowy
            System.out.println("SYSTEM: SUKCES! Zostałeś zarejestrowany.");
        } else {
            System.out.println("SYSTEM: Rejestracja anulowana (brak płatności).");
        }
    }

    // --- EXTENSION POINT: Płatności (z pętlą 'jump to 1') ---
    private boolean obslugaPlatnosciOnline(double kwota) {
        boolean sukcesPlatnosci = false;
        
        do {
            System.out.println("\n--- [EXTENSION] SYSTEM PŁATNOŚCI ---");
            System.out.println("SYSTEM: Przekierowanie do operatora płatności...");

            // Symulacja zewnętrznego serwisu
            boolean statusBanku = systemPlatnosci.procesujPlatnoscOnline(kwota);

            if (statusBanku) {
                // Krok 4 scenariusza Extension
                System.out.println("DOSTAWCA: Płatność przyjęta.");
                sukcesPlatnosci = true;
            } else {
                // Krok 5 scenariusza Extension
                System.out.println("DOSTAWCA: Błąd! Brak środków lub błąd karty.");
                System.out.println("SYSTEM: Płatność nieudana.");
                
                // Krok 5.2: jump to 1 (Zapytanie użytkownika)
                System.out.print("SYSTEM: Czy chcesz spróbować ponownie? (wpisz 't' aby tak, cokolwiek innego aby anulować): ");
                String decyzja = scanner.nextLine();
                
                if (!decyzja.equalsIgnoreCase("t")) {
                    return false; // Rezygnacja
                }
                // Jeśli 't', pętla do-while leci od nowa
            }
        } while (!sukcesPlatnosci);

        return true;
    }

    // --- EXTENSION POINT: Email ---
    private void wyslaniePotwierdzenia() {
        System.out.println("\n--- [EXTENSION] SYSTEM MAILOWY ---");
        systemMailowy.wyslijEmailPotwierdzajacy("jan@test.pl");
        System.out.println("SYSTEM: Zlecono wysyłkę potwierdzenia.");
    }
}