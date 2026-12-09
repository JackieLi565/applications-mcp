package ca.jackielhx;

// Exception wrapper class for this project.
public class ApplicationException extends RuntimeException {
    public ApplicationException(String message) {
        super("Error: " + message);
    }

    public ApplicationException(String message, Throwable cause) {
        super("Error: " + message, cause);
    }
}
