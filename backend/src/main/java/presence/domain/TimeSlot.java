package presence.domain;

import java.time.Duration;
import java.time.LocalTime;

public record TimeSlot(LocalTime start, LocalTime end) {

    public TimeSlot {
        if (start == null || end == null)
            throw new IllegalArgumentException("El tramo necesita una hora de inicio y otra de fin");
    }

    public static TimeSlot of(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end));
    }

    // de 22:00 a 08:00 termina al día siguiente, y de 08:00 a 08:00 dura un día entero
    public boolean endsNextDay() {
        return !end.isAfter(start);
    }

    public Duration duration() {
        Duration duration = Duration.between(start, end);
        return endsNextDay() ? duration.plusDays(1) : duration;
    }

    // daysLater indica cuántos días después empieza el otro tramo, 0 si es el mismo día
    public boolean overlaps(TimeSlot other, int daysLater) {
        Duration untilOther = Duration.between(start, other.start).plusDays(daysLater);
        return untilOther.compareTo(duration()) < 0
                && untilOther.plus(other.duration()).isPositive();
    }
}
