package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2),
                "C01");

        // Act
        List<Chambre> dispo2Pers = rechercheService.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(),
                dispo);
        List<Chambre> dispo3Pers = rechercheService.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3),
                reservationService.getReservations(),
                dispo);

        // Assert
        assertEquals(2, dispo2Pers.size());
        assertEquals(List.of("CH102", "CH103"),
                dispo2Pers.stream().map(Chambre::getNumero).toList());
        assertEquals(1, dispo3Pers.size());
        assertEquals("CH102", dispo3Pers.get(0).getNumero());
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Reservation r1 = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2),
                "C01");
        assertNotNull(r1);

        // Act
        assertTrue(reservationService.annuler(r1.getId(), "C01", false));
        List<Chambre> dispoApresAnnulation = rechercheService.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(),
                dispo);

        // Assert
        assertEquals(3, dispoApresAnnulation.size());
    }
}