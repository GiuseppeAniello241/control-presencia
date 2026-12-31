package presence.domain;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceEvaluatorTest {

    private static final ZoneId ZONE = ZoneId.of("Atlantic/Canary");
    private static final LocalDate FRIDAY = LocalDate.of(2027, 1, 8);
    private static final LocalDate SUNDAY = LocalDate.of(2027, 1, 10);
    private static final Instant LATER = at("2027-01-20T12:00");

    private final Person person = new Person("P01", "Persona de prueba", null, Role.WORKER);
    private final Schedule office = new ContinuousSchedule("1", "Oficina", Duration.ofMinutes(10),
            Map.of(DayOfWeek.FRIDAY, TimeSlot.of("08:00", "15:00")));
    private final Schedule restaurant = new SplitSchedule("2", "Restaurante", Duration.ofMinutes(5),
            Map.of(DayOfWeek.FRIDAY, List.of(TimeSlot.of("12:00", "16:00"), TimeSlot.of("20:00", "00:00"))));
    private final Schedule nights = new RotatingSchedule("3", "Hospital", Duration.ofMinutes(10), FRIDAY, 8,
            Map.of(0, new Turn("Noche", TimeSlot.of("22:00", "08:00"))));

    @Test
    void officeWithLateArrival() {
        DayReport report = evaluator(office, "2027-01-08T08:17", "2027-01-08T15:01").report(FRIDAY, LATER);

        assertEquals(Duration.ofMinutes(6 * 60 + 44), report.worked());
        assertEquals(Duration.ofMinutes(-16), report.deviation());
        assertEquals(List.of(new Incident(IncidentType.LATE_ARRIVAL, at("2027-01-08T08:00"), Duration.ofMinutes(17))),
                report.incidents());
    }

    @Test
    void restaurantWithEarlyLeave() {
        DayReport report = evaluator(restaurant, "2027-01-08T11:58", "2027-01-08T16:03",
                "2027-01-08T20:00", "2027-01-08T23:30").report(FRIDAY, LATER);

        assertEquals(Duration.ofMinutes(-25), report.deviation());
        assertEquals(List.of(new Incident(IncidentType.EARLY_LEAVE, at("2027-01-09T00:00"), Duration.ofMinutes(30))),
                report.incidents());
    }

    @Test
    void nightCountsOnTheDayItStarts() {
        DayReport report = evaluator(nights, "2027-01-08T21:55", "2027-01-09T08:05").report(FRIDAY, LATER);

        assertEquals(Duration.ofMinutes(10 * 60 + 10), report.worked());
        assertEquals(DayStatus.OK, report.status());
    }

    @Test
    void guardOfAWholeDay() {
        Guard guard = new Guard("1", "P01", SUNDAY, TimeSlot.of("08:00", "08:00"), Duration.ofMinutes(10));
        DayReport report = evaluator(nights, List.of(guard), "2027-01-10T07:50", "2027-01-11T08:10")
                .report(SUNDAY, LATER);

        assertEquals(Duration.ofMinutes(20), report.deviation());
        assertEquals(DayStatus.OK, report.status());
    }

    @Test
    void forgottenExitExpires() {
        AttendanceEvaluator evaluator = evaluator(office, "2027-01-08T08:00");

        assertEquals(PresenceStatus.PRESENT, evaluator.statusAt(at("2027-01-08T18:59")));
        assertEquals(PresenceStatus.PENDING_EXIT, evaluator.statusAt(at("2027-01-08T19:00")));
        assertEquals(List.of(new Incident(IncidentType.MISSING_EXIT, at("2027-01-08T08:00"), Duration.ZERO)),
                evaluator.report(FRIDAY, LATER).incidents());
    }

    @Test
    void absenceThroughTheDay() {
        AttendanceEvaluator evaluator = evaluator(office);

        assertEquals(PresenceStatus.OUT, evaluator.statusAt(at("2027-01-08T08:10")));
        assertEquals(PresenceStatus.LATE, evaluator.statusAt(at("2027-01-08T08:11")));
        assertEquals(PresenceStatus.ABSENT, evaluator.statusAt(at("2027-01-08T15:00")));
        assertEquals(IncidentType.ABSENCE, evaluator.report(FRIDAY, LATER).incidents().getFirst().type());
    }

    @Test
    void entriesAndExitsMustAlternate() {
        PresenceException twice = assertThrows(PresenceException.class, () -> evaluator(office,
                List.of(punch(PunchType.IN, "2027-01-08T08:17"), punch(PunchType.IN, "2027-01-08T09:00")), List.of()));
        PresenceException noEntry = assertThrows(PresenceException.class, () -> evaluator(office,
                List.of(punch(PunchType.OUT, "2027-01-08T15:00")), List.of()));

        assertEquals(ErrorCode.ALREADY_IN, twice.code());
        assertEquals("Ya hay una entrada abierta desde las 08:17", twice.getMessage());
        assertEquals(ErrorCode.NOT_IN, noEntry.code());
    }

    private AttendanceEvaluator evaluator(Schedule schedule, String... times) {
        return evaluator(schedule, List.of(), times);
    }

    // las horas son una entrada, una salida, una entrada...
    private AttendanceEvaluator evaluator(Schedule schedule, List<Guard> guards, String... times) {
        List<Punch> punches = new ArrayList<>();
        for (int i = 0; i < times.length; i++)
            punches.add(punch(i % 2 == 0 ? PunchType.IN : PunchType.OUT, times[i]));
        return evaluator(schedule, punches, guards);
    }

    private AttendanceEvaluator evaluator(Schedule schedule, List<Punch> punches, List<Guard> guards) {
        Assignment assignment = new Assignment("1", schedule, Target.person("P01"), FRIDAY, null);
        WorkCalendar calendar = new WorkCalendar(person, List.of(assignment), List.of(), guards, ZONE);
        return new AttendanceEvaluator(calendar, new PunchHistory(calendar, punches));
    }

    private static Punch punch(PunchType type, String time) {
        return new Punch(time, "P01", type, at(time), PunchSource.WEB, false);
    }

    private static Instant at(String time) {
        return LocalDateTime.parse(time).atZone(ZONE).toInstant();
    }
}
