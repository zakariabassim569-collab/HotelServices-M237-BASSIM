package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2), new Chambre("CH102", 4));
        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10), LocalDate.of(2027, 8, 15), 2);

        // Act
        // 1. Recherche initiale
        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue, sejour, reservationService.getReservations(), dispo);
        // 2. Réservation par C01 sur CH101
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        // 3. Tentative concurrente de C02 sur CH101 -> refusée
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        // 4. Annulation par la réception
        boolean annulee = reservationService.annuler(r1.getId(), "REC01", true);
        // 5. Nouvelle recherche après annulation
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue, sejour, reservationService.getReservations(), dispo);

        // Assert
        assertAll(
            () -> assertEquals(2, dispoAvant.size()),
            () -> assertNotNull(r1),
            () -> assertNull(r2),
            () -> assertTrue(annulee),
            () -> assertEquals(2, dispoApres.size()),
            () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);

        // Act
        // 1. Dates invalides
        List<Chambre> resInvalide = recherche.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 9, 15), LocalDate.of(2027, 9, 10), 4),
                reservationService.getReservations(),
                dispo);
        // 2. Recherche corrigée pour 4 personnes
        Demande demandeValide = new Demande(
                LocalDate.of(2027, 9, 10), LocalDate.of(2027, 9, 14), 4);
        List<Chambre> resValide = recherche.rechercher(
                catalogue, demandeValide, reservationService.getReservations(), dispo);
        // 3. Tentative sur CH101 (capacité 2 insuffisante pour 4)
        Reservation echecCh101 = reservationService.reserver(ch101, demandeValide, "C03");
        // 4. Réservation finale sur CH102
        Reservation succesCh102 = reservationService.reserver(ch102, demandeValide, "C03");

        // Assert
        assertAll(
            () -> assertEquals(0, resInvalide.size()),
            () -> assertEquals(1, resValide.size()),
            () -> assertEquals("CH102", resValide.get(0).getNumero()),
            () -> assertNull(echecCh101),
            () -> assertNotNull(succesCh102),
            () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), 2));
        }
        Demande periode = new Demande(
                LocalDate.of(2027, 10, 1), LocalDate.of(2027, 10, 5), 2);
        for (int i = 0; i < 200; i++) {
            reservationService.reserver(catalogue.get(i), periode, "C" + i);
        }

        // Act & Assert
        List<Chambre> disponibles = assertTimeout(Duration.ofMillis(100), () ->
                recherche.rechercher(
                        catalogue, periode, reservationService.getReservations(), dispo));
        assertEquals(300, disponibles.size());
    }
}