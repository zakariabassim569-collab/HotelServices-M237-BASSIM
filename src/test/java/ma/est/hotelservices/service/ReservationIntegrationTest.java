package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        // Act
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));
        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        // Act
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r2);
        long actives = reservationService.getReservations().stream()
                .filter(res -> res.getStatut() == StatutReservation.CONFIRMEE)
                .count();
        assertEquals(1, actives);
        assertTrue(reservationService.getReservations().contains(r2));
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        // Act
        reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C01");
        reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2), "C01");
        reservationService.reserver(ch102,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C02");

        List<Reservation> reservationsC01 = reservationService.getReservations().stream()
                .filter(r -> reservationService.consulter(r.getId(), "C01", false) != null)
                .toList();
        List<Reservation> reservationsC02 = reservationService.getReservations().stream()
                .filter(r -> reservationService.consulter(r.getId(), "C02", false) != null)
                .toList();

        // Assert
        assertEquals(2, reservationsC01.size());
        assertEquals(1, reservationsC02.size());
        assertEquals(3, reservationService.getReservations().size());
    }
}