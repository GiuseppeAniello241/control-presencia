package presence.application.port.out;

import presence.domain.Change;

import java.time.Instant;
import java.util.List;

public interface ChangeLog {

    void add(Change change);

    // desde from hasta until, sin incluir este último
    List<Change> findBetween(Instant from, Instant until);
}
