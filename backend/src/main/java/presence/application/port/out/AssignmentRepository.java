package presence.application.port.out;

import presence.domain.Assignment;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository {

    // si ya existe, cambia su último día
    void save(Assignment assignment);

    Optional<Assignment> find(String id);

    List<Assignment> findAll();
}
