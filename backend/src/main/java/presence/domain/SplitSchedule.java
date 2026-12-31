package presence.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record SplitSchedule(String id, String name, Duration tolerance,
                            Map<DayOfWeek, List<TimeSlot>> week) implements Schedule {

    public SplitSchedule {
        Schedule.check(name, tolerance);
        if (week == null || week.isEmpty())
            throw new IllegalArgumentException("El horario debe tener al menos un día de trabajo");
        week = sorted(week);
        checkOverlaps(week);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date) {
        return week.getOrDefault(date.getDayOfWeek(), List.of());
    }

    private static Map<DayOfWeek, List<TimeSlot>> sorted(Map<DayOfWeek, List<TimeSlot>> week) {
        Map<DayOfWeek, List<TimeSlot>> result = new EnumMap<>(DayOfWeek.class);
        week.forEach((day, slots) -> {
            if (slots.isEmpty())
                throw new IllegalArgumentException("Cada día de trabajo necesita al menos un tramo");
            result.put(day, TimeSlot.inOrder(slots));
        });
        return Map.copyOf(result);
    }

    // el último tramo de un día puede pisar el primero del siguiente
    private static void checkOverlaps(Map<DayOfWeek, List<TimeSlot>> week) {
        week.forEach((day, slots) -> {
            List<TimeSlot> next = week.get(day.plus(1));
            if (next != null && slots.getLast().overlaps(next.getFirst(), 1))
                throw new IllegalArgumentException("Hay tramos que se pisan entre un día y el siguiente");
        });
    }
}
