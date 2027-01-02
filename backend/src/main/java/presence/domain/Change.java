package presence.domain;

import java.time.Instant;

// una línea del registro de cambios. La persona es null si el cambio no afecta a nadie en concreto
public record Change(Instant at, String author, ChangeAction action, String personCode,
                     String detail, String reason) {
}
