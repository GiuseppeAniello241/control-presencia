package presence.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

// tiempo entre una entrada y su salida. Mientras no hay salida, end es null
public record WorkInterval(LocalDate day, Instant start, Instant end, Instant expiresAt) {

    public WorkInterval close(Instant at) {
        return new WorkInterval(day, start, at, expiresAt);
    }

    public boolean isOpen() {
        return end == null;
    }

    // una entrada caduca si pasa demasiado tiempo sin que se fiche la salida
    public boolean hasExpiredAt(Instant now) {
        return isOpen() && !now.isBefore(expiresAt);
    }

    // si falta la salida, solo se tiene en cuenta para los turnos de su día
    public boolean covers(Shift shift) {
        if (isOpen() && !shift.day().equals(day)) return false;
        Instant until = isOpen() ? expiresAt : end;
        return start.isBefore(shift.end()) && until.isAfter(shift.start());
    }

    public Duration worked() {
        return isOpen() ? Duration.ZERO : Duration.between(start, end);
    }
}
