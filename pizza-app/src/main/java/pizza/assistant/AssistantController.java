package pizza.assistant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Order assistant: answers questions about the menu, offers, prices and delivery times in German.
 * <p>
 * The model decides which {@link AssistantTools} to call; Spring AI runs the calls and sends the
 * results back to the model until it answers in text.
 */
@RestController
@Profile("default | order")
public class AssistantController {

    public static final String ASSISTANT_ENDPOINT = "/assistant";

    private static final Logger LOG = LoggerFactory.getLogger(AssistantController.class);

    static final String SYSTEM_PROMPT = """
            You are the order assistant of a pizza delivery service. Answer in German, briefly and politely.
            Use the tools for products, prices, offers and delivery times; never invent them.
            You cannot place orders. If the customer wants to order, quote the total and tell them
            to confirm the order in the app.
            """;

    private final ChatClient chatClient;

    public AssistantController(ChatClient.Builder chatClientBuilder, AssistantTools assistantTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(assistantTools)
                .build();
    }

    @PostMapping(ASSISTANT_ENDPOINT)
    public AssistantAnswer ask(@RequestBody AssistantQuestion question) {
        String answer = chatClient.prompt()
                .user(question.message())
                .call()
                .content();
        return new AssistantAnswer(answer);
    }

    /**
     * The model provider failed: no or wrong API key, rate limit, timeout. Without this handler the
     * request would be forwarded to /error, which only admins may see, and a customer would get 403.
     */
    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail handleModelFailure(RuntimeException ex) {
        LOG.warn("Assistant failed: {}", ex.toString());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Der Assistent ist gerade nicht erreichbar.");
    }

    public record AssistantQuestion(String message) {
    }

    public record AssistantAnswer(String answer) {
    }
}
