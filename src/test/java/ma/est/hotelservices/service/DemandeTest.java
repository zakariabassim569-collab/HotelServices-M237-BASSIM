package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    @DisplayName("Cas 1 : arrivee null doit retourner false")
    void arriveeNulleDoitRetournerFalse() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 2 : depart null doit retourner false")
    void departNullDoitRetournerFalse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 3 : arrivee égale au départ (0 nuit) doit retourner false")
    void arriveeEgaleDepartDoitRetournerFalse() {
        Demande demande = demande(10, 10, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 4 : arrivee postérieure au départ doit retourner false")
    void arriveePosterieureAuDepartDoitRetournerFalse() {
        Demande demande = demande(12, 10, 2);

        assertFalse(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}