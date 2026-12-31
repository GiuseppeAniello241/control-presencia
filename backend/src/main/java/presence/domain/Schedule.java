package presence.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public interface Schedule {

    String id();

    String name();

    // margen antes de contar un retraso o una salida temprana
    Duration tolerance();

    // tramos que empiezan ese día, en orden. Si no se trabaja, la lista está vacía
    List<TimeSlot> slotsOn(LocalDate date);

    static void check(String name, Duration tolerance) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("El horario necesita un nombre");
        if (tolerance == null || tolerance.isNegative())
            throw new IllegalArgumentException("La tolerancia no puede ser negativa");
    }
}
