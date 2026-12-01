package pizza.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import pizza.assistant.AssistantController;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Talks to the MCP server like an MCP client does: JSON-RPC over Streamable HTTP on a real port.
 * Needs neither an API key nor a model.
 */
// src/test/resources/application.properties replaces the one of the application: set what the test relies on
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.ai.mcp.server.name=pizza",
        "spring.ai.mcp.server.protocol=STREAMABLE"
})
class McpServerIntegrationTest {

    private static final String ADMIN = "Basic " + Base64.getEncoder().encodeToString("admin:pwd".getBytes(StandardCharsets.UTF_8));

    private static final String INITIALIZE = """
            {"jsonrpc": "2.0", "id": 1, "method": "initialize",
             "params": {"protocolVersion": "2025-06-18", "capabilities": {},
                        "clientInfo": {"name": "test", "version": "1.0"}}}""";

    @LocalServerPort
    int port;

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void mcpEndpoint_requiresAdmin() throws Exception {
        assertThat(post("/mcp", INITIALIZE, null, null).statusCode()).isEqualTo(401);
    }

    @Test
    void assistantEndpoint_requiresLogin() throws Exception {
        assertThat(post(AssistantController.ASSISTANT_ENDPOINT, "{\"message\": \"Hallo\"}", null, null).statusCode())
                .isEqualTo(401);
    }

    @Test
    void initialize_thenListAndCallTools() throws Exception {
        // handshake: the server answers with its name and a session id
        HttpResponse<String> init = post("/mcp", INITIALIZE, ADMIN, null);
        assertThat(init.statusCode()).isEqualTo(200);
        assertThat(init.body()).contains("\"name\":\"pizza\"");
        String sessionId = init.headers().firstValue("Mcp-Session-Id").orElseThrow();

        assertThat(post("/mcp", """
                {"jsonrpc": "2.0", "method": "notifications/initialized"}""", ADMIN, sessionId).statusCode())
                .isEqualTo(202);

        // the three @McpTool methods, marked read-only
        String tools = post("/mcp", """
                {"jsonrpc": "2.0", "id": 2, "method": "tools/list"}""", ADMIN, sessionId).body();
        assertThat(tools)
                .contains("\"search-products\"", "\"order-status\"", "\"current-offers\"")
                .contains("\"readOnlyHint\":true")
                .doesNotContain("\"listProducts\""); // the assistant's tools stay inside the application

        // a tool call with the sample data of DataLoader.Sample
        String hits = post("/mcp", """
                {"jsonrpc": "2.0", "id": 3, "method": "tools/call",
                 "params": {"name": "search-products", "arguments": {"query": "salat"}}}""", ADMIN, sessionId).body();
        assertThat(hits).contains("Thunfisch Salat").doesNotContain("Pizza Margarita");
    }

    private HttpResponse<String> post(String path, String json, String authorization, String sessionId)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json, text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        if (sessionId != null) {
            request.header("Mcp-Session-Id", sessionId);
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
