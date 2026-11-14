package pizza.common.error;

import org.springframework.http.HttpStatus;

/**
 * Base class of all exceptions that carry the HTTP status they should be reported with.
 */
public class ManagedException extends RuntimeException {

    private final HttpStatus status;

    public ManagedException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
