package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RapportReservationsTest {
    private final LocalDateTime debut = LocalDateTime.of(2026, 12, 15, 9, 0);

    private Reservation res(long id, int minutes) {
        return new Reservation(id, "CAM-01", "Equipe", debut, debut.plusMinutes(minutes));
    }

    @Test
    void dureeTotale() {
        assertEquals(90, RapportReservations.dureeTotaleMinutes(List.of(res(1, 30), res(2, 60))));
    }

    @Test
    void categories() {
        assertEquals("COURTE", RapportReservations.categorie(10));
        assertEquals("MOYENNE", RapportReservations.categorie(60));
        assertEquals("LONGUE", RapportReservations.categorie(200));
        assertEquals("JOURNEE", RapportReservations.categorie(600));
    }

    @Test
    void resumeVide() {
        assertEquals("Aucune reservation", RapportReservations.resume(List.of()));
    }

    @Test
    void resumeNonVide() {
        assertEquals("2 reservation(s), 90 minutes, MOYENNE",
                RapportReservations.resume(List.of(res(1, 30), res(2, 60))));
    }


    @Test
    void plusLongue() {
        var r = RapportReservations.plusLongue(List.of(res(1, 30), res(2, 60), res(3, 45)));
        assertEquals(2, r.id());
        assertNull(RapportReservations.plusLongue(List.of()));
    }
}