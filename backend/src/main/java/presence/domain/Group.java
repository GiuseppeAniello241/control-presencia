package presence.domain;

public record Group(String id, String name) {

    public Group {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("El grupo necesita un nombre");
    }
}
