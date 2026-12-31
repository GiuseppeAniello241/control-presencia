package presence.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// compara lo que tocaba trabajar con lo que se ha fichado
public class AttendanceEvaluator {

    private final WorkCalendar calendar;
    private final List<WorkInterval> intervals;

    public AttendanceEvaluator(WorkCalendar calendar, PunchHistory history) {
        this.calendar = calendar;
        this.intervals = history.intervals();
    }

    public DayReport report(LocalDate day, Instant now) {
        List<Shift> shifts = calendar.shiftsOn(day);
        List<WorkInterval> ofTheDay = intervalsOf(day);

        List<Incident> incidents = new ArrayList<>();
        shifts.forEach(shift -> incidents.addAll(incidentsIn(shift, now)));
        ofTheDay.stream()
                .filter(interval -> interval.hasExpiredAt(now))
                .forEach(interval -> incidents.add(
                        new Incident(IncidentType.MISSING_EXIT, interval.start(), Duration.ZERO)));

        return new DayReport(day, dayStatus(day, shifts, ofTheDay, incidents, now), shifts, ofTheDay,
                List.copyOf(incidents));
    }

    public PresenceStatus statusAt(Instant now) {
        Optional<WorkInterval> open = intervals.isEmpty() ? Optional.empty()
                : Optional.of(intervals.getLast()).filter(WorkInterval::isOpen);
        if (open.isPresent())
            return open.get().hasExpiredAt(now) ? PresenceStatus.PENDING_EXIT : PresenceStatus.PRESENT;

        // el último turno que ya ha empezado, que puede ser la noche de ayer si aún no ha acabado
        LocalDate today = calendar.dayOf(now);
        return Stream.of(today.minusDays(1), today)
                .flatMap(day -> calendar.shiftsOn(day).stream())
                .filter(shift -> !shift.start().isAfter(now))
                .filter(shift -> shift.day().equals(today) || shift.isRunningAt(now))
                .reduce((previous, next) -> next)
                .filter(shift -> covering(shift).isEmpty())
                .map(shift -> missedStatus(shift, now))
                .orElse(PresenceStatus.OUT);
    }

    private PresenceStatus missedStatus(Shift shift, Instant now) {
        if (!shift.isRunningAt(now)) return PresenceStatus.ABSENT;
        return now.isAfter(shift.start().plus(shift.tolerance())) ? PresenceStatus.LATE : PresenceStatus.OUT;
    }

    private List<Incident> incidentsIn(Shift shift, Instant now) {
        List<WorkInterval> covering = covering(shift);
        boolean finished = !now.isBefore(shift.end());
        if (covering.isEmpty())
            return finished
                    ? List.of(new Incident(IncidentType.ABSENCE, shift.start(), shift.duration()))
                    : List.of();

        List<Incident> incidents = new ArrayList<>();
        Duration delay = Duration.between(shift.start(), covering.getFirst().start());
        if (delay.compareTo(shift.tolerance()) > 0)
            incidents.add(new Incident(IncidentType.LATE_ARRIVAL, shift.start(), delay));

        // hasta que no acaba el turno no se sabe si va a volver
        WorkInterval last = covering.getLast();
        if (finished && !last.isOpen()) {
            Duration missing = Duration.between(last.end(), shift.end());
            if (missing.compareTo(shift.tolerance()) > 0)
                incidents.add(new Incident(IncidentType.EARLY_LEAVE, shift.end(), missing));
        }
        return incidents;
    }

    private DayStatus dayStatus(LocalDate day, List<Shift> shifts, List<WorkInterval> ofTheDay,
                                List<Incident> incidents, Instant now) {
        if (!incidents.isEmpty()) return DayStatus.INCIDENT;
        if (ofTheDay.stream().anyMatch(WorkInterval::isOpen)) return DayStatus.IN_PROGRESS;
        if (shifts.isEmpty()) return calendar.hasScheduleOn(day) ? DayStatus.DAY_OFF : DayStatus.NO_SCHEDULE;
        return now.isBefore(shifts.getLast().end()) ? DayStatus.IN_PROGRESS : DayStatus.OK;
    }

    private List<WorkInterval> covering(Shift shift) {
        return intervals.stream().filter(interval -> interval.covers(shift)).toList();
    }

    private List<WorkInterval> intervalsOf(LocalDate day) {
        return intervals.stream().filter(interval -> interval.day().equals(day)).toList();
    }
}
