package presence.domain;

import java.time.Instant;

// la incidencia se reconoce por la persona, el tipo y la hora, porque no se guarda en ningún sitio
public record Justification(String id, String personCode, IncidentType type, Instant at, String reason,
                            Instant createdAt, JustificationStatus status,
                            String resolvedBy, String comment, Instant resolvedAt) {

    public Justification {
        if (personCode == null || type == null || at == null)
            throw new IllegalArgumentException("Hay que indicar qué incidencia se justifica");
        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Hay que escribir el motivo");
    }

    public static Justification pending(String id, String personCode, Incident incident, String reason, Instant now) {
        return new Justification(id, personCode, incident.type(), incident.at(), reason, now,
                JustificationStatus.PENDING, null, null, null);
    }

    public Justification resolve(Person manager, boolean accepted, String comment, Instant now) {
        if (status != JustificationStatus.PENDING)
            throw new PresenceException(ErrorCode.ALREADY_RESOLVED, "Esta justificación ya está resuelta");
        if (manager.role() != Role.MANAGER || manager.code().equals(personCode))
            throw new PresenceException(ErrorCode.NOT_ALLOWED, "Tiene que resolverla otro responsable");
        return new Justification(id, personCode, type, at, reason, createdAt,
                accepted ? JustificationStatus.ACCEPTED : JustificationStatus.REJECTED,
                manager.code(), comment, now);
    }

    public boolean isFor(String personCode, Incident incident) {
        return this.personCode.equals(personCode) && type == incident.type() && at.equals(incident.at());
    }
}
