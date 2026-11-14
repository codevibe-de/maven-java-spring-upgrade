package pizza.common.error;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.util.Objects;

/**
 * Error payload returned by the REST API.
 */
public class ExceptionDto {

    @Schema(example = "NOT_FOUND")
    private final HttpStatus status;

    @Schema(example = "XxxxxxNotFoundException")
    private final String type;

    @Schema(example = "For <attribute-name> `<attribute-value>`")
    private final String message;

    public ExceptionDto(HttpStatus status, String type, String message) {
        this.status = status;
        this.type = type;
        this.message = message;
    }

    public static ExceptionDto of(ManagedException ex) {
        return new ExceptionDto(
                ex.getStatus(),
                ex.getClass().getSimpleName(),
                ex.getMessage()
        );
    }

    public static ExceptionDto of(HttpStatus status, Exception ex) {
        return new ExceptionDto(
                status,
                ex.getClass().getSimpleName(),
                ex.getMessage()
        );
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ExceptionDto that = (ExceptionDto) o;
        return status == that.status
                && Objects.equals(type, that.type)
                && Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(status, type, message);
    }

    @Override
    public String toString() {
        return "ExceptionDto{" +
                "status=" + status +
                ", type='" + type + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
