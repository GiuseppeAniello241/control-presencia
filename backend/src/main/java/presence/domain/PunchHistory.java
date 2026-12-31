package presence.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// une cada entrada con su salida y comprueba que se van alternando
public class PunchHistory {

    private static final Duration AFTER_LAST_SHIFT = Duration.ofHours(4);
    private static final Duration WITHOUT_SHIFT = Duration.ofHours(12);

    private final WorkCalendar calendar;
    private final List<Punch> punches;
    private final List<WorkInterval> intervals = new ArrayList<>();

    public PunchHistory(WorkCalendar calendar, List<Punch> punches) {
        this.calendar = calendar;
        this.punches = punches.stream()
                .filter(punch -> !punch.voided())
                .sorted(Comparator.comparing(Punch::at))
                .toList();
        this.punches.forEach(this::apply);
    }

    public PunchHistory add(Punch punch) {
        List<Punch> all = new ArrayList<>(punches);
        all.add(punch);
        return new PunchHistory(calendar, all);
    }

    public List<WorkInterval> intervals() {
        return List.copyOf(intervals);
    }

    public Optional<WorkInterval> last() {
        return intervals.isEmpty() ? Optional.empty() : Optional.of(intervals.getLast());
    }

    private void apply(Punch punch) {
        // una entrada caducada ya no cuenta como abierta
        Optional<WorkInterval> open = last()
                .filter(WorkInterval::isOpen)
                .filter(interval -> !interval.hasExpiredAt(punch.at()));
        if (punch.type() == PunchType.IN) enter(punch.at(), open);
        else leave(punch.at(), open);
    }

    private void enter(Instant at, Optional<WorkInterval> open) {
        if (open.isPresent())
            throw new PresenceException(ErrorCode.ALREADY_IN,
                    "Ya hay una entrada abierta desde las " + timeOf(open.get().start()));
        intervals.add(calendar.shiftFor(at)
                .map(shift -> new WorkInterval(shift.day(), at, null, endOfDay(shift.day()).plus(AFTER_LAST_SHIFT)))
                .orElseGet(() -> new WorkInterval(calendar.dayOf(at), at, null, at.plus(WITHOUT_SHIFT))));
    }

    private void leave(Instant at, Optional<WorkInterval> open) {
        if (open.isEmpty())
            throw new PresenceException(ErrorCode.NOT_IN, "No hay ninguna entrada abierta");
        intervals.set(intervals.size() - 1, open.get().close(at));
    }

    private Instant endOfDay(LocalDate day) {
        return calendar.shiftsOn(day).getLast().end();
    }

    private String timeOf(Instant instant) {
        return DateTimeFormatter.ofPattern("HH:mm").withZone(calendar.zone()).format(instant);
    }
}
