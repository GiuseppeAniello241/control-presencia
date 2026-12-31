package presence.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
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
            result.put(day, slots.stream().sorted(Comparator.comparing(TimeSlot::start)).toList());
        });
        return Map.copyOf(result);
    }

    // como están ordenados, basta con comparar cada tramo con el siguiente
    private static void checkOverlaps(Map<DayOfWeek, List<TimeSlot>> week) {
        week.forEach((day, slots) -> {
            for (int i = 1; i < slots.size(); i++)
                if (slots.get(i - 1).overlaps(slots.get(i), 0))
                    throw new IllegalArgumentException("Hay tramos que se pisan en el mismo día");

            List<TimeSlot> next = week.get(day.plus(1));
            if (next != null && slots.getLast().overlaps(next.getFirst(), 1))
                throw new IllegalArgumentException("Hay tramos que se pisan entre un día y el siguiente");
        });
    }
}
