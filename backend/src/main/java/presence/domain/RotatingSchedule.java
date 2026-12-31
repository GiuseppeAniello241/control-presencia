package presence.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

// turns indica el turno de cada día del ciclo, empezando en 0. Los días que no aparecen son libres
public record RotatingSchedule(String id, String name, Duration tolerance, LocalDate cycleStart,
                               int cycleDays, Map<Integer, Turn> turns) implements Schedule {

    public RotatingSchedule {
        Schedule.check(name, tolerance);
        if (cycleStart == null || cycleDays < 1)
            throw new IllegalArgumentException("El ciclo necesita una fecha de inicio y al menos un día");
        if (turns == null || turns.isEmpty())
            throw new IllegalArgumentException("El ciclo debe tener al menos un turno");
        for (int day : turns.keySet())
            if (day < 0 || day >= cycleDays)
                throw new IllegalArgumentException("Hay turnos fuera del ciclo");
        turns = Map.copyOf(turns);
        checkOverlaps(turns, cycleDays);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date) {
        Turn turn = turns.get(dayOfCycle(date));
        return turn == null ? List.of() : List.of(turn.slot());
    }

    // floorMod para que el ciclo también valga con fechas anteriores al inicio
    private int dayOfCycle(LocalDate date) {
        return Math.floorMod(ChronoUnit.DAYS.between(cycleStart, date), cycleDays);
    }

    // después del último día del ciclo viene otra vez el primero
    private static void checkOverlaps(Map<Integer, Turn> turns, int cycleDays) {
        turns.forEach((day, turn) -> {
            Turn next = turns.get((day + 1) % cycleDays);
            if (next != null && turn.slot().overlaps(next.slot(), 1))
                throw new IllegalArgumentException("Hay turnos que se pisan entre un día y el siguiente");
        });
    }
}
