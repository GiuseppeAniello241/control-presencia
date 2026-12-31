package presence.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WorkCalendarTest {

    private static final ZoneId ZONE = ZoneId.of("Atlantic/Canary");
    private static final Duration TOLERANCE = Duration.ofMinutes(10);
    private static final TimeSlot MORNING = TimeSlot.of("08:00", "15:00");
    private static final TimeSlot AFTERNOON = TimeSlot.of("15:00", "22:00");
    private static final TimeSlot NIGHT = TimeSlot.of("22:00", "08:00");
    private static final LocalDate START = LocalDate.of(2027, 1, 4);

    private final Person nurse = new Person("H01", "Persona de prueba", "hospital", Role.WORKER);
    // 2 mañanas, 2 tardes, 2 noches y 2 libres
    private final Schedule hospital = new RotatingSchedule("1", "Hospital", TOLERANCE, START, 8, Map.of(
            0, new Turn("Mañana", MORNING), 1, new Turn("Mañana", MORNING),
            2, new Turn("Tarde", AFTERNOON), 3, new Turn("Tarde", AFTERNOON),
            4, new Turn("Noche", NIGHT), 5, new Turn("Noche", NIGHT)));
    private final Assignment toGroup = new Assignment("1", hospital, Target.group("hospital"), START, null);

    @Test
    void turnsRepeatEveryCycle() {
        WorkCalendar calendar = calendar(List.of(toGroup), List.of(), List.of());

        assertEquals(List.of(shift(START, MORNING)), calendar.shiftsOn(START));
        assertEquals(List.of(shift(START.plusDays(4), NIGHT)), calendar.shiftsOn(START.plusDays(4)));
        assertTrue(calendar.shiftsOn(START.plusDays(6)).isEmpty());
        assertEquals(List.of(shift(START.plusDays(8), MORNING)), calendar.shiftsOn(START.plusDays(8)));
        assertFalse(calendar.hasScheduleOn(START.minusDays(1)));
    }

    @Test
    void guardReplacesTheShiftsItOverlaps() {
        Guard guard = new Guard("1", "H01", START, TimeSlot.of("08:00", "08:00"), TOLERANCE);
        WorkCalendar calendar = calendar(List.of(toGroup), List.of(), List.of(guard));

        assertEquals(List.of(shift(START, guard.slot())), calendar.shiftsOn(START));
        assertEquals(List.of(shift(START.plusDays(1), MORNING)), calendar.shiftsOn(START.plusDays(1)));
    }

    @Test
    void personGoesBeforeGroup() {
        Schedule afternoons = new RotatingSchedule("2", "Tardes", TOLERANCE, START, 1,
                Map.of(0, new Turn("Tarde", AFTERNOON)));
        Assignment toPerson = new Assignment("2", afternoons, Target.person("H01"), START, null);
        ScheduleException holiday = new ScheduleException("1", Target.group("hospital"),
                START.plusDays(1), List.of(), "Festivo");
        WorkCalendar calendar = calendar(List.of(toGroup, toPerson), List.of(holiday), List.of());

        assertEquals(List.of(shift(START, AFTERNOON)), calendar.shiftsOn(START));
        // cualquier excepción cuenta más que el horario
        assertTrue(calendar.shiftsOn(START.plusDays(1)).isEmpty());
    }

    @Test
    void nightOfTheClockChangeLastsOneHourLess() {
        // la madrugada del 28 de marzo de 2027 se adelanta el reloj
        assertEquals(Duration.ofHours(9), shift(LocalDate.of(2027, 3, 27), NIGHT).duration());
    }

    private WorkCalendar calendar(List<Assignment> assignments, List<ScheduleException> exceptions,
                                  List<Guard> guards) {
        return new WorkCalendar(nurse, assignments, exceptions, guards, ZONE);
    }

    private static Shift shift(LocalDate day, TimeSlot slot) {
        return Shift.of(day, slot, TOLERANCE, ZONE);
    }
}
