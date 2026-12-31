package presence.domain;

import java.time.LocalDate;

// lastDay es null mientras la asignación no tenga fecha de fin
public record Assignment(String id, Schedule schedule, Target target, LocalDate firstDay, LocalDate lastDay) {

    public Assignment {
        if (schedule == null || target == null || firstDay == null)
            throw new IllegalArgumentException("La asignación necesita un horario, un destinatario y una fecha de inicio");
        if (lastDay != null && lastDay.isBefore(firstDay))
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio");
    }

    public boolean covers(LocalDate date) {
        return !date.isBefore(firstDay) && (lastDay == null || !date.isAfter(lastDay));
    }

    // si dos periodos coinciden, uno de los dos contiene el primer día del otro
    public boolean overlaps(Assignment other) {
        return target.equals(other.target) && (covers(other.firstDay) || other.covers(firstDay));
    }
}
