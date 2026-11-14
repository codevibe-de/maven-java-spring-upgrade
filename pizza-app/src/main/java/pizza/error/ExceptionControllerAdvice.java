package pizza.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pizza.common.error.ExceptionDto;
import pizza.common.error.ManagedException;
import pizza.customer.CustomerNotFoundException;
import pizza.order.OrderNotFoundException;
import pizza.product.ProductNotFoundException;

@RestControllerAdvice
public class ExceptionControllerAdvice {

    @ExceptionHandler({CustomerNotFoundException.class, ProductNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ExceptionDto handleNotFoundExceptions(ManagedException ex) {
        return ExceptionDto.of(ex);
    }

    @ResponseBody
    @ExceptionHandler(ManagedException.class)
    public ResponseEntity<ExceptionDto> handleManagedException(ManagedException ex) {
        return new ResponseEntity<>(
                ExceptionDto.of(ex),
                ex.getStatus());
    }

    /**
     * Exceptions that do not carry their own HTTP status.
     */
    @ExceptionHandler({OrderNotFoundException.class, IllegalStateException.class, IllegalArgumentException.class})
    public ResponseEntity<ExceptionDto> handleOtherExceptions(RuntimeException ex) {
        HttpStatus status;
        if (ex instanceof OrderNotFoundException) {
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof IllegalStateException) {
            IllegalStateException ise = (IllegalStateException) ex;
            status = ise.getCause() instanceof InterruptedException
                    ? HttpStatus.SERVICE_UNAVAILABLE
                    : HttpStatus.CONFLICT;
        } else if (ex instanceof IllegalArgumentException) {
            status = HttpStatus.BAD_REQUEST;
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(ExceptionDto.of(status, ex), status);
    }
}
