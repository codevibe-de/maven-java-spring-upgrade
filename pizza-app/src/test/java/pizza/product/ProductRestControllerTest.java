package pizza.product;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class) // initializes @Captor; Boot 4 no longer does
public class ProductRestControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductRepository productRepository;

    // required for verifying call on mock since we don't know the exact List type
    @Captor
    ArgumentCaptor<List<Product>> productListCaptor;

    /**
     * Uploads products via CSV using a mocked ProductRepositoy
     */
    @Test
    void uploadProductsCsv() throws Exception {
        // given
        String csvData = "productId,name,price\nABC-123,Coca Cola, 1.99";
        Mockito.clearInvocations(productRepository);

        // when
        ResultActions resultActions = this.mockMvc
                .perform(put(ProductRestController.UPLOAD_CSV_ENDPOINT)
                        .with(httpBasic("admin", "pwd"))
                        .contentType("text/csv")
                        .content(csvData))
                .andDo(MockMvcResultHandlers.print());

        // then
        resultActions.andExpect(status().isCreated());

        Mockito.verify(productRepository).saveAll(productListCaptor.capture());
        List<Product> dataList = productListCaptor.getValue();
        assertThat(dataList).hasSize(1);

        assertThat(dataList.get(0).getProductId()).isEqualTo("ABC-123");
        assertThat(dataList.get(0).getName()).isEqualTo("Coca Cola");
        assertThat(dataList.get(0).getPrice()).isEqualTo(1.99);
        assertThat(dataList.get(0)).hasFieldOrPropertyWithValue("productId", "ABC-123");
    }

    /**
     * The shop front end of the customer calls the product list with a trailing slash.
     */
    @Test
    void getProductsWithTrailingSlash() throws Exception {
        // given
        Mockito.when(productRepository.findAll())
                .thenReturn(List.of(new Product("P-11", "Pizza Margherita", 7.5)));

        // when
        ResultActions resultActions = this.mockMvc
                .perform(get(ProductRestController.GET_MANY_ENDPOINT + "/")
                        .with(httpBasic("admin", "pwd")));

        // then
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value("P-11"));
    }

}
