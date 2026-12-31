package presence.domain;

import java.time.Duration;
import java.time.Instant;

// at es la hora prevista que no se cumplió o, si falta la salida, la hora de la entrada
public record Incident(IncidentType type, Instant at, Duration length) {
}
