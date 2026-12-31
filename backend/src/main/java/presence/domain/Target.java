package presence.domain;

// a quién se aplica una asignación o una excepción
public record Target(Type type, String id) {

    public enum Type {PERSON, GROUP}

    public Target {
        if (type == null || id == null || id.isBlank())
            throw new IllegalArgumentException("Hay que indicar una persona o un grupo");
    }

    public static Target person(String code) {
        return new Target(Type.PERSON, code);
    }

    public static Target group(String id) {
        return new Target(Type.GROUP, id);
    }
}
