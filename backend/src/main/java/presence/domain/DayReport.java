package presence.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public record DayReport(LocalDate day, DayStatus status, List<Shift> shifts, List<WorkInterval> intervals,
                        List<Incident> incidents) {

    public Duration planned() {
        return shifts.stream().map(Shift::duration).reduce(Duration.ZERO, Duration::plus);
    }

    public Duration worked() {
        return intervals.stream().map(WorkInterval::worked).reduce(Duration.ZERO, Duration::plus);
    }

    // negativa si se ha trabajado menos de lo previsto
    public Duration deviation() {
        return worked().minus(planned());
    }
}
