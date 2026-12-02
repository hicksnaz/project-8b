package careerhub.service;

/** Thrown when an action would violate a system rule (duplicate registration, full event, etc.). */
public class BusinessRuleException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
