package presence.domain;

import java.time.Instant;

// un fichaje no se borra ni se cambia, solo se puede anular
public record Punch(String id, String personCode, PunchType type, Instant at, PunchSource source, boolean voided) {

    public Punch {
        if (personCode == null || type == null || at == null || source == null)
            throw new IllegalArgumentException("El fichaje necesita persona, tipo, hora y origen");
    }
}
