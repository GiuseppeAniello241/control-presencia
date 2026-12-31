package presence.domain;

import java.time.LocalDate;
import java.util.List;

// cambia el horario de un día. Sin tramos es un día libre, como un festivo
public record ScheduleException(String id, Target target, LocalDate date, List<TimeSlot> slots, String reason) {

    public ScheduleException {
        if (target == null || date == null || slots == null)
            throw new IllegalArgumentException("La excepción necesita un destinatario, una fecha y sus tramos");
        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Hay que indicar el motivo de la excepción");
        slots = TimeSlot.inOrder(slots);
    }
}
