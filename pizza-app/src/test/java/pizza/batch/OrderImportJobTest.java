package pizza.batch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pizza.order.OrderRepository;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the job with the demo files from {@code data/import}.
 */
@SpringBootTest(properties = "app.data-loader=sample")
@SpringBatchTest
class OrderImportJobTest {

    private static final Path IMPORT_DIR = Path.of("data", "import");

    @Autowired
    JobOperatorTestUtils jobOperatorTestUtils;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void skipsBrokenLines(@TempDir Path tempDir) throws Exception {
        Path file = copy("orders-2026-12-02.csv", tempDir);
        long ordersBefore = orderRepository.count();

        JobExecution execution = jobOperatorTestUtils.startJob(parametersFor(file));

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        StepExecution step = execution.getStepExecutions().iterator().next();
        assertThat(step.getReadCount()).isEqualTo(14);
        assertThat(step.getWriteCount()).isEqualTo(13);
        assertThat(step.getReadSkipCount()).isEqualTo(1);    // quantity "zwei"
        assertThat(step.getProcessSkipCount()).isEqualTo(1); // product P-99
        assertThat(orderRepository.count()).isEqualTo(ordersBefore + 13);
    }

    @Test
    void restartsAfterLastCommittedChunk(@TempDir Path tempDir) throws Exception {
        Path file = copy("orders-2026-12-03.csv", tempDir);
        JobParameters parameters = parametersFor(file);
        long ordersBefore = orderRepository.count();

        // first run: line 12 has quantity -2, chunks 1 and 2 (lines 1 to 10) are committed
        JobExecution failed = jobOperatorTestUtils.startJob(parameters);
        assertThat(failed.getStatus()).isEqualTo(BatchStatus.FAILED);
        assertThat(orderRepository.count()).isEqualTo(ordersBefore + 10);

        // fix the file, start again with the same parameters: same job instance, next execution
        Files.writeString(file, Files.readString(file).replace(";-2", ";2"));
        JobExecution restarted = jobOperatorTestUtils.startJob(parameters);

        assertThat(restarted.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(restarted.getJobInstance().getId()).isEqualTo(failed.getJobInstance().getId());
        assertThat(restarted.getStepExecutions().iterator().next().getReadCount()).isEqualTo(5);
        assertThat(orderRepository.count()).isEqualTo(ordersBefore + 15);

        // a completed instance does not run twice
        assertThatThrownBy(() -> jobOperatorTestUtils.startJob(parameters))
                .isInstanceOf(JobInstanceAlreadyCompleteException.class);
    }

    private static Path copy(String name, Path tempDir) throws Exception {
        return Files.copy(IMPORT_DIR.resolve(name), tempDir.resolve(name));
    }

    private static JobParameters parametersFor(Path file) {
        return new JobParametersBuilder()
                .addString(OrderImportJobConfig.FILE_PARAMETER, file.toAbsolutePath().toString())
                .toJobParameters();
    }
}
