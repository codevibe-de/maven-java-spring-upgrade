package pizza.common.error;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionDtoTest {

    @Test
    void ofManagedException() {
        // given
        ManagedException ex = new ManagedException(HttpStatus.CONFLICT, "already there");

        // when
        ExceptionDto dto = ExceptionDto.of(ex);

        // then
        assertThat(dto.status()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(dto.type()).isEqualTo("ManagedException");
        assertThat(dto.message()).isEqualTo("already there");
        assertThat(dto).isEqualTo(new ExceptionDto(HttpStatus.CONFLICT, "ManagedException", "already there"));
    }
}
