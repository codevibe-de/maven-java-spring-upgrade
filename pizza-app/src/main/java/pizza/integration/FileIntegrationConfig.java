package pizza.integration;

import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.integration.annotation.InboundChannelAdapter;
import org.springframework.integration.annotation.Poller;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.file.inbound.FileReadingMessageSource;
import org.springframework.integration.file.filters.SimplePatternFileListFilter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.transaction.support.TransactionOperations;
import tools.jackson.core.JacksonException;

import java.io.File;
import java.util.Map;

/**
 * Places orders from JSON files dropped into {@code ./data} (relative to the working directory),
 * see {@code data/template.json}.
 */
@Configuration
@EnableIntegration
@ConditionalOnProperty(name = "app.integration.enabled", havingValue = "true", matchIfMissing = true)
public class FileIntegrationConfig {

    //
    // constants
    //

    private static final Logger LOG = LoggerFactory.getLogger(FileIntegrationConfig.class);
    private static final String FILE_DATA_DIR = "./data";

    @Bean
    @Profile("default | order")
    public MessageChannel fileChannel() {
        return new DirectChannel();
    }


    @Bean
    @InboundChannelAdapter(value = "fileChannel", poller = @Poller(fixedDelay = "5000"))
    @Profile("default | order")
    public MessageSource<File> fileReadingMessageSource() {
        var sourceReader = new FileReadingMessageSource();
        sourceReader.setDirectory(new File(FILE_DATA_DIR));
        sourceReader.setFilter(new SimplePatternFileListFilter("order*.json"));
        return sourceReader;
    }


    @Bean
    @ServiceActivator(inputChannel = "fileChannel")
    @Profile("default | order")
    public MessageHandler fileWritingMessageHandler(ObjectMapper jsonMapper, ApplicationEventPublisher events,
                                                    TransactionOperations transactions) {
        return msg -> {
            if (msg.getPayload() instanceof File file) {
                LOG.debug("Handling message for order file: " + file.getAbsolutePath());
                try {
                    OrderFileRequest orderFileRequest = jsonMapper.readValue(file, OrderFileRequest.class);
                    // the event publication registry stores the event in this transaction, before the
                    // file is deleted; the order module places the order after the commit
                    transactions.executeWithoutResult(_ -> events.publishEvent(new OrderFileReceived(
                            orderFileRequest.phoneNumber,
                            orderFileRequest.productQuantities
                    )));
                } catch (JacksonException e) {
                    e.printStackTrace();
                } finally {
                    if (!file.delete()) {
                        LOG.info("Failed to delete JSON order file: {}", file.getAbsolutePath());
                    }

                }
            }
        };
    }

    public static class OrderFileRequest {
        public String phoneNumber;
        public Map<String, Integer> productQuantities;
    }
}
