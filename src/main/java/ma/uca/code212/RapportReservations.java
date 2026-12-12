package ma.uca.code212;

import java.time.Duration;
import java.util.List;

public final class RapportReservations {
    private RapportReservations() {}

    public static long dureeTotaleMinutes(List<Reservation> reservations) {
        long total = 0;
        for (Reservation r : reservations) {
            total += Duration.between(r.debut(), r.fin()).toMinutes();
        }
        return total;
    }

    public static String categorie(long minutes) {
        if (minutes < 30) {
            return "COURTE";
        } else if (minutes < 120) {
            return "MOYENNE";
        } else if (minutes < 480) {
            return "LONGUE";
        }
        return "JOURNEE";
    }

    public static String resume(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            return "Aucune reservation";
        }
        long total = dureeTotaleMinutes(reservations);
        String categorie = categorie(total);
        StringBuilder sb = new StringBuilder();
        sb.append(reservations.size()).append(" reservation(s), ");
        sb.append(total).append(" minutes, ");
        sb.append(categorie);
        return sb.toString();
    }

    public static Reservation plusLongue(List<Reservation> reservations) {
        Reservation meilleure = null;
        long max = -1;
        for (Reservation r : reservations) {
            long d = Duration.between(r.debut(), r.fin()).toMinutes();
            if (d > max) {
                max = d;
                meilleure = r;
            }
        }
        return meilleure;
    }
}