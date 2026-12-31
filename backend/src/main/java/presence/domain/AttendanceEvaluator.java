package presence.domain;

import java.time.LocalDate;
import java.util.List;

// compara lo que tocaba trabajar con lo que se ha fichado
public class AttendanceEvaluator {

    private final WorkCalendar calendar;
    private final List<WorkInterval> intervals;

    public AttendanceEvaluator(WorkCalendar calendar, PunchHistory history) {
        this.calendar = calendar;
        this.intervals = history.intervals();
    }

    public DayReport report(LocalDate day) {
        return new DayReport(day, calendar.shiftsOn(day), intervalsOf(day));
    }

    private List<WorkInterval> intervalsOf(LocalDate day) {
        return intervals.stream().filter(interval -> interval.day().equals(day)).toList();
    }
}
