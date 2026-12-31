package presence.domain;

import java.time.Duration;
import java.time.LocalDate;

public record Guard(String id, String personCode, LocalDate date, TimeSlot slot, Duration tolerance) {

    public Guard {
        if (personCode == null || date == null || slot == null)
            throw new IllegalArgumentException("La guardia necesita una persona, una fecha y un tramo");
        if (tolerance == null || tolerance.isNegative())
            throw new IllegalArgumentException("La tolerancia no puede ser negativa");
    }
}
