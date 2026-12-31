package presence.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// junta el horario, las excepciones y las guardias de una persona para saber qué le toca cada día
public class WorkCalendar {

    private final Person person;
    private final List<Assignment> assignments;
    private final List<ScheduleException> exceptions;
    private final List<Guard> guards;
    private final ZoneId zone;

    public WorkCalendar(Person person, List<Assignment> assignments, List<ScheduleException> exceptions,
                        List<Guard> guards, ZoneId zone) {
        this.person = person;
        this.assignments = List.copyOf(assignments);
        this.exceptions = List.copyOf(exceptions);
        this.guards = guards.stream().filter(guard -> guard.personCode().equals(person.code())).toList();
        this.zone = zone;
    }

    public List<Shift> shiftsOn(LocalDate date) {
        List<Shift> guardShifts = guards.stream().map(this::toShift).toList();
        // la guardia sustituye a los tramos normales que pise
        Stream<Shift> regular = regularShiftsOn(date).stream()
                .filter(shift -> guardShifts.stream().noneMatch(shift::overlaps));
        Stream<Shift> starting = guardShifts.stream().filter(guard -> guard.day().equals(date));
        return Stream.concat(regular, starting).sorted(Comparator.comparing(Shift::start)).toList();
    }

    public boolean hasScheduleOn(LocalDate date) {
        return exceptionOn(date).isPresent() || assignmentOn(date).isPresent()
                || guards.stream().anyMatch(guard -> guard.date().equals(date));
    }

    public ZoneId zone() {
        return zone;
    }

    private List<Shift> regularShiftsOn(LocalDate date) {
        Optional<Schedule> schedule = assignmentOn(date).map(Assignment::schedule);
        Duration tolerance = schedule.map(Schedule::tolerance).orElse(Duration.ZERO);
        return exceptionOn(date).map(ScheduleException::slots)
                .or(() -> schedule.map(s -> s.slotsOn(date)))
                .orElse(List.of()).stream()
                .map(slot -> Shift.of(date, slot, tolerance, zone))
                .toList();
    }

    private Shift toShift(Guard guard) {
        return Shift.of(guard.date(), guard.slot(), guard.tolerance(), zone);
    }

    private Optional<ScheduleException> exceptionOn(LocalDate date) {
        List<ScheduleException> ofTheDay = exceptions.stream()
                .filter(exception -> exception.date().equals(date)).toList();
        return targets()
                .flatMap(target -> ofTheDay.stream().filter(exception -> exception.target().equals(target)))
                .findFirst();
    }

    private Optional<Assignment> assignmentOn(LocalDate date) {
        List<Assignment> current = assignments.stream()
                .filter(assignment -> assignment.covers(date)).toList();
        return targets()
                .flatMap(target -> current.stream().filter(assignment -> assignment.target().equals(target)))
                .findFirst();
    }

    // lo asignado a la persona va antes que lo de su grupo
    private Stream<Target> targets() {
        Target self = Target.person(person.code());
        return person.groupId() == null ? Stream.of(self) : Stream.of(self, Target.group(person.groupId()));
    }
}
