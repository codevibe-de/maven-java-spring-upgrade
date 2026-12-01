package pizza.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.JobParameter;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.PlatformTransactionManager;
import pizza.customer.CustomerNotFoundException;
import pizza.customer.CustomerService;
import pizza.order.OrderService;
import pizza.product.ProductNotFoundException;
import pizza.product.ProductService;

import java.util.Map;

/**
 * Bulk import of orders from a CSV file, see {@code data/import/*.csv}.
 * <p>
 * Contrast to {@link pizza.integration.FileIntegrationConfig}: one file there is one order, a
 * broken file is logged and deleted. Here one file holds a whole day of orders: they are
 * committed in chunks, broken lines are skipped and counted, and a failed run restarts after the
 * last committed chunk.
 */
@Configuration
@Profile("default | order")
public class OrderImportJobConfig {

    private static final Logger LOG = LoggerFactory.getLogger(OrderImportJobConfig.class);

    public static final String JOB_NAME = "orderImportJob";
    public static final String FILE_PARAMETER = "file";

    // small on purpose, so that the demo shows several commits; real jobs use 100 to 1000
    static final int CHUNK_SIZE = 5;

    @Bean
    public Job orderImportJob(JobRepository jobRepository, Step importOrdersStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(importOrdersStep)
                .build();
    }

    @Bean
    public Step importOrdersStep(JobRepository jobRepository,
                                 PlatformTransactionManager transactionManager,
                                 FlatFileItemReader<OrderImportLine> orderImportReader,
                                 ItemProcessor<OrderImportLine, OrderImportLine> orderImportProcessor,
                                 ItemWriter<OrderImportLine> orderImportWriter) {
        return new StepBuilder("importOrdersStep", jobRepository)
                .<OrderImportLine, OrderImportLine>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager) // default would be a resourceless one
                .reader(orderImportReader)
                .processor(orderImportProcessor)
                .writer(orderImportWriter)
                .faultTolerant()
                .skip(FlatFileParseException.class, CustomerNotFoundException.class, ProductNotFoundException.class)
                .skipLimit(10)
                .retry(TransientDataAccessException.class)
                .retryLimit(3)
                .listener(new OrderImportListener())
                .build();
    }

    /**
     * Step scoped: a new reader per run, created with the file of that run. Its read position is
     * stored in the step's execution context after every chunk, that is what makes it restartable.
     */
    @Bean
    @StepScope
    public FlatFileItemReader<OrderImportLine> orderImportReader(@JobParameter(FILE_PARAMETER) String file) {
        return new FlatFileItemReaderBuilder<OrderImportLine>()
                .name("orderImportReader")
                .resource(new FileSystemResource(file))
                .linesToSkip(1) // header
                .delimited().delimiter(";").names("phoneNumber", "productId", "quantity")
                .targetType(OrderImportLine.class)
                .build();
    }

    /**
     * Checks a line against the master data. Unknown customers and products are skipped; a
     * quantity of zero or less is a broken export: the job stops, so that someone fixes the file.
     */
    @Bean
    public ItemProcessor<OrderImportLine, OrderImportLine> orderImportProcessor(CustomerService customerService,
                                                                                ProductService productService) {
        return line -> {
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be positive: " + line);
            }
            customerService.getCustomerByPhoneNumber(line.phoneNumber());
            productService.getProduct(line.productId());
            return line;
        };
    }

    /**
     * Places the orders of one chunk; all of them are committed together with the reader position.
     */
    @Bean
    public ItemWriter<OrderImportLine> orderImportWriter(OrderService orderService) {
        return chunk -> {
            for (OrderImportLine line : chunk) {
                orderService.placeOrder(line.phoneNumber(), Map.of(line.productId(), line.quantity()));
            }
            LOG.info("Placed {} orders", chunk.size());
        };
    }
}
