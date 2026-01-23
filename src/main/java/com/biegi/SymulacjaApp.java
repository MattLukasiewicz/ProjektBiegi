package com.biegi;

import java.util.List;

import com.biegi.external.AuthService;
import com.biegi.external.BazaDanych;
import com.biegi.external.SystemMailowy;
import com.biegi.external.SystemPlatnosci;
import com.biegi.facade.ManagerRejestracji;
import com.biegi.model.FormularzZgloszeniowy;
import com.biegi.model.Wydarzenie;

public class SymulacjaApp {

    public static void main(String[] args) {
        // 1. Przygotowanie "udawanych" systemów zewnętrznych (Stuby)
        
        // Udawana baza
        BazaDanych bazaStub = new BazaDanych() {
            @Override
            public List<Wydarzenie> pobierzWydarzenia() {
                return List.of(new Wydarzenie("Maraton Warszawski", 150.00));
            }
            @Override
            public void zapiszZgloszenie(FormularzZgloszeniowy formularz, int id) {
                System.out.println("[DB] INSERT INTO zgloszenia VALUES ('" + formularz.imie + "')");
            }
        };

        // Udawany system autoryzacji (od razu zalogowany)
        AuthService authStub = new AuthService() {
            private boolean zalogowany = false; // Na starcie niezalogowany
            @Override
            public boolean jestZalogowany() { return zalogowany; }
            @Override
            public void zalogujUzytkownika() { 
                System.out.println("[AUTH] Użytkownik wpisuje hasło... OK.");
                zalogowany = true; 
            }
        };

        // Udawany system płatności (Możemy sterować czy działa)
        SystemPlatnosci platnoscStub = new SystemPlatnosci() {
            private int licznikProb = 0;
            @Override
            public boolean procesujPlatnoscOnline(double kwota) {
                licznikProb++;
                // SYMULACJA: Pierwsza próba się nie udaje, druga się udaje!
                // To pozwoli pokazać działanie pętli "jump to 1"
                if (licznikProb == 1) {
                    System.out.println("[BANK] Odmowa transakcji (brak środków).");
                    return false;
                } else {
                    System.out.println("[BANK] Transakcja zaakceptowana.");
                    return true;
                }
            }
        };

        // Udawany mail
        SystemMailowy mailStub = email -> System.out.println("[MAIL] Wysłano do: " + email);

        // 2. Uruchomienie Managera
        ManagerRejestracji manager = new ManagerRejestracji(bazaStub, authStub, platnoscStub, mailStub);
        
        // Start scenariusza
        manager.procesRejestracjiNaWydarzenie();
    }
}