package presence.application.port.out;

import presence.domain.Punch;

import java.util.List;

public interface PunchRepository {

    void save(Punch punch);

    void markVoided(String id);

    // todos los de la persona por orden de hora, también los anulados
    List<Punch> findByPerson(String personCode);
}
