package presence.application.port.out;

import presence.domain.Justification;

import java.util.List;
import java.util.Optional;

public interface JustificationRepository {

    void save(Justification justification);

    Optional<Justification> find(String id);

    List<Justification> findAll();
}
