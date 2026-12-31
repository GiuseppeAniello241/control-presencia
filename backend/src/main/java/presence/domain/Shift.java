package presence.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

// un tramo colocado en una fecha. Un turno de noche pertenece al día en que empieza
public record Shift(LocalDate day, Instant start, Instant end, Duration tolerance) {

    public static Shift of(LocalDate day, TimeSlot slot, Duration tolerance, ZoneId zone) {
        LocalDate lastDay = slot.endsNextDay() ? day.plusDays(1) : day;
        return new Shift(day,
                day.atTime(slot.start()).atZone(zone).toInstant(),
                lastDay.atTime(slot.end()).atZone(zone).toInstant(),
                tolerance);
    }

    public Duration duration() {
        return Duration.between(start, end);
    }

    public boolean isRunningAt(Instant instant) {
        return !instant.isBefore(start) && instant.isBefore(end);
    }

    public boolean overlaps(Shift other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
