package presence.domain;

public class PresenceException extends RuntimeException {

    private final ErrorCode code;

    public PresenceException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode code() {
        return code;
    }
}
