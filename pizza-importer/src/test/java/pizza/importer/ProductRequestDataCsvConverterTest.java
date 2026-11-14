package pizza.importer;

import com.fasterxml.jackson.databind.cfg.PackageVersion;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpInputMessage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

class ProductRequestDataCsvConverterTest {

    @Test
    void readInternal() throws IOException {
        // given
        String csv = "productId,name,price\na,b,1";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(csv.getBytes());
        HttpInputMessage mockedMessage = Mockito.mock(HttpInputMessage.class);
        Mockito.when(mockedMessage.getBody()).thenReturn(inputStream);

        // when
        List<ProductRequestData> dataList = new ProductRequestDataCsvConverter().readInternal(
                null,
                mockedMessage
        );

        // then
        Assertions.assertThat(dataList).isNotNull();
        Assertions.assertThat(dataList).hasSize(1);
        Assertions.assertThat(dataList.get(0).getProductId()).isEqualTo("a");
        Assertions.assertThat(dataList.get(0).getName()).isEqualTo("b");
        Assertions.assertThat(dataList.get(0).getPrice()).isEqualTo(1);
    }

    /**
     * Documents the version mix this module runs with: the CSV module is pinned to 2.11.4 while
     * Spring Boot manages jackson-databind 2.13.x.
     */
    @Test
    void runsWithMixedJacksonVersions() {
        Assertions.assertThat(com.fasterxml.jackson.dataformat.csv.PackageVersion.VERSION.toString())
                .isEqualTo("2.11.4");
        Assertions.assertThat(PackageVersion.VERSION.getMinorVersion())
                .isEqualTo(13);
    }
}
