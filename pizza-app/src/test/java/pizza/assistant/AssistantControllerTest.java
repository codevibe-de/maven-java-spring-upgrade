package pizza.assistant;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import pizza.delivery.DeliveryTimeEstimator;
import pizza.order.OrderService;
import pizza.product.ProductService;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Runs the tool calling loop of the {@link ChatClient} against a scripted model: no API key, no
 * network, the same answer every time.
 */
class AssistantControllerTest {

    @Test
    void ask_runsRequestedToolAndReturnsFinalAnswer() {
        // given: the model first asks for a tool, then answers with the tool result
        var model = new ScriptedChatModel(
                AssistantMessage.builder()
                        .toolCalls(List.of(new AssistantMessage.ToolCall(
                                "call-1", "function", "estimateDeliveryMinutes", "{\"postalCode\":\"40302\"}")))
                        .build(),
                new AssistantMessage("Ihre Pizza ist in etwa 27 Minuten da."));
        DeliveryTimeEstimator estimator = mock(DeliveryTimeEstimator.class);
        when(estimator.estimateMinutes("40302")).thenReturn(27);
        var tools = new AssistantTools(mock(ProductService.class), mock(OrderService.class), estimator);
        var controller = new AssistantController(ChatClient.builder(model), tools);

        // when
        var answer = controller.ask(new AssistantController.AssistantQuestion("Wie lange dauert es nach 40302?"));

        // then
        assertThat(answer.answer()).isEqualTo("Ihre Pizza ist in etwa 27 Minuten da.");
        assertThat(model.prompts).hasSize(2);
        assertThat(model.prompts.getFirst().getInstructions().getFirst())
                .isInstanceOf(SystemMessage.class)
                .extracting(Message::getText).asString().contains("pizza delivery service");
        // the second request carries the result of the tool call back to the model
        assertThat(model.prompts.get(1).getInstructions().getLast())
                .isInstanceOfSatisfying(ToolResponseMessage.class, response ->
                        assertThat(response.getResponses().getFirst().responseData()).isEqualTo("27"));
    }

    /**
     * Returns the given replies in order and records every prompt.
     * <p>
     * It must offer {@link ToolCallingChatOptions}: with plain {@link ChatOptions} the
     * ToolCallingAdvisor of the ChatClient takes the model for one without tools and runs no loop.
     */
    static class ScriptedChatModel implements ChatModel {

        final List<Prompt> prompts = new ArrayList<>();
        private final Deque<AssistantMessage> replies;

        ScriptedChatModel(AssistantMessage... replies) {
            this.replies = new ArrayDeque<>(List.of(replies));
        }

        @Override
        public ChatOptions getOptions() {
            return ToolCallingChatOptions.builder().build();
        }

        @Override
        public ChatResponse call(Prompt prompt) {
            prompts.add(prompt);
            return new ChatResponse(List.of(new Generation(replies.removeFirst())));
        }
    }
}
