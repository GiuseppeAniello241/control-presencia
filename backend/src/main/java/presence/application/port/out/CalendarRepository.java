package presence.application.port.out;

import presence.domain.Guard;
import presence.domain.ScheduleException;

import java.util.List;
import java.util.Optional;

// las guardias y excepciones canceladas no aparecen en las búsquedas
public interface CalendarRepository {

    void save(Guard guard);

    Optional<Guard> findGuard(String id);

    List<Guard> findGuards();

    void cancelGuard(String id);

    void save(ScheduleException exception);

    Optional<ScheduleException> findException(String id);

    List<ScheduleException> findExceptions();

    void cancelException(String id);
}
