package presence.application.port.out;

import presence.domain.Schedule;

import java.util.List;
import java.util.Optional;

public interface ScheduleRepository {

    void save(Schedule schedule);

    Optional<Schedule> find(String id);

    List<Schedule> findAll();
}
