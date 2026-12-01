package pizza;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The test resources' application.properties replaces the main one, so the endpoint is exposed here.
 */
@SpringBootTest(properties = {
        "app.integration.enabled=false",
        "management.endpoints.web.exposure.include=modulith"
})
@AutoConfigureMockMvc
class ModulithEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void describesApplicationModules() throws Exception {
        mockMvc.perform(get("/actuator/modulith").with(httpBasic("admin", "pwd")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order.basePackage").value("pizza.order"));
    }
}
