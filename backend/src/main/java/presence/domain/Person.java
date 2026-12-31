package presence.domain;

// el grupo es opcional, puede ser null
public record Person(String code, String name, String groupId, Role role) {

    public Person {
        if (code == null || code.isBlank() || name == null || name.isBlank())
            throw new IllegalArgumentException("La persona necesita un código y un nombre");
        if (role == null)
            throw new IllegalArgumentException("Falta indicar si es trabajador o responsable");
    }
}
