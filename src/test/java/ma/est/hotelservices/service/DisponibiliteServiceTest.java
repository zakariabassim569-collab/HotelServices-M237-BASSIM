package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of(reservation)));
    }

    @Test
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(chambre, demande, List.of(reservation)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        boolean resultat = service.disponible(chambre, demande, List.of());

        assertFalse(resultat);
    }

    @Test
    void datesInvalidesOuNullesDoiventEtreRefusees() {
        Demande memeJour = demande(10, 10, 2);
        Demande datesInversees = demande(12, 10, 2);
        Demande arriveeNulle = new Demande(null, LocalDate.of(2027, 6, 10), 2);
        Demande departNull = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(service.disponible(chambre, memeJour, List.of()));
        assertFalse(service.disponible(chambre, datesInversees, List.of()));
        assertFalse(service.disponible(chambre, arriveeNulle, List.of()));
        assertFalse(service.disponible(chambre, departNull, List.of()));
    }

    @ParameterizedTest
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    void bornesDeSejourFaceAUneReservationExistante(
            int jourArrivee, int jourDepart, boolean attendu) {
        Reservation reservationExistante = reservation(5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);
        boolean resultat = service.disponible(
                chambre, demande, List.of(reservationExistante));
        if (attendu) {
            assertTrue(resultat);
        } else {
            assertFalse(resultat);
        }
    }
    @Test
    void listeReservationsNulleDoitRetournerTrueSansException() {
        Demande demande = demande(8, 12, 2);
        boolean resultat = service.disponible(chambre, demande, null);
        assertTrue(resultat);
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}