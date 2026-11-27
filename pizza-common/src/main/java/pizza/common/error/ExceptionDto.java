package pizza.common.error;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

/**
 * Error payload returned by the REST API.
 */
public record ExceptionDto(
        @Schema(example = "NOT_FOUND") HttpStatus status,
        @Schema(example = "XxxxxxNotFoundException") String type,
        @Schema(example = "For <attribute-name> `<attribute-value>`") String message) {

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
}
