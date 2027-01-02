package presence.application.port.out;

import java.util.function.Supplier;

public interface Transaction {

    // si algo falla no se guarda nada. Las operaciones se hacen de una en una
    <T> T run(Supplier<T> operation);
}
