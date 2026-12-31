package presence.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ContinuousSchedule(String id, String name, Duration tolerance,
                                 Map<DayOfWeek, TimeSlot> week) implements Schedule {

    public ContinuousSchedule {
        Schedule.check(name, tolerance);
        if (week == null || week.isEmpty())
            throw new IllegalArgumentException("El horario debe tener al menos un día de trabajo");
        week = Map.copyOf(week);
        checkOverlaps(week);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date) {
        TimeSlot slot = week.get(date.getDayOfWeek());
        return slot == null ? List.of() : List.of(slot);
    }

    // un tramo que pasa de medianoche puede pisar el del día siguiente
    private static void checkOverlaps(Map<DayOfWeek, TimeSlot> week) {
        week.forEach((day, slot) -> {
            TimeSlot next = week.get(day.plus(1));
            if (next != null && slot.overlaps(next, 1))
                throw new IllegalArgumentException("Hay tramos que se pisan entre un día y el siguiente");
        });
    }
}
