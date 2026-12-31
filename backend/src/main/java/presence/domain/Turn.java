package presence.domain;

public record Turn(String name, TimeSlot slot) {

    public Turn {
        if (name == null || name.isBlank() || slot == null)
            throw new IllegalArgumentException("El turno necesita un nombre y un tramo");
    }
}
