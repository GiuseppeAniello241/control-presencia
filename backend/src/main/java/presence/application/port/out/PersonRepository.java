package presence.application.port.out;

import presence.domain.Group;
import presence.domain.Person;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {

    void save(Person person);

    Optional<Person> find(String code);

    List<Person> findAll();

    void saveGroup(Group group);

    Optional<Group> findGroup(String id);

    List<Group> findGroups();
}
