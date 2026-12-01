package pizza.batch;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pizza.common.error.ExceptionDto;

import java.nio.file.Path;

/**
 * Starts the order import for a file in {@code ./data/import}. Starting it again with the same file
 * restarts a failed run and is rejected for a completed one.
 */
@RestController
@Profile("default | order")
public class OrderImportRestController {

    public static final String IMPORT_ENDPOINT = "/batch/order-import";

    private static final Path IMPORT_DIR = Path.of("data", "import").toAbsolutePath().normalize();

    private final JobOperator jobOperator;
    private final Job orderImportJob;

    public OrderImportRestController(JobOperator jobOperator, Job orderImportJob) {
        this.jobOperator = jobOperator;
        this.orderImportJob = orderImportJob;
    }

    @PostMapping(IMPORT_ENDPOINT)
    public ImportResult importOrders(@RequestParam String file) throws Exception {
        Path path = IMPORT_DIR.resolve(file).normalize();
        if (!path.startsWith(IMPORT_DIR)) {
            throw new IllegalArgumentException("File must be in " + IMPORT_DIR + ": " + file);
        }
        // the file is the identifying parameter: same file, same job instance
        JobParameters parameters = new JobParametersBuilder()
                .addString(OrderImportJobConfig.FILE_PARAMETER, path.toString())
                .toJobParameters();
        return ImportResult.of(this.jobOperator.start(this.orderImportJob, parameters));
    }

    @ExceptionHandler(JobInstanceAlreadyCompleteException.class)
    public ResponseEntity<ExceptionDto> handleAlreadyComplete(JobInstanceAlreadyCompleteException ex) {
        return new ResponseEntity<>(ExceptionDto.of(HttpStatus.CONFLICT, ex), HttpStatus.CONFLICT);
    }

    public record ImportResult(long jobInstanceId, long jobExecutionId, String status,
                               long read, long written, long skipped, String exitDescription) {

        static ImportResult of(JobExecution execution) {
            var steps = execution.getStepExecutions();
            // a failed run carries the stack trace; its root cause is the last "Caused by" line
            String exitDescription = execution.getExitStatus().getExitDescription();
            String description = exitDescription.lines()
                    .filter(line -> line.startsWith("Caused by: "))
                    .reduce((first, second) -> second)
                    .orElse(exitDescription.lines().findFirst().orElse(""));
            return new ImportResult(
                    execution.getJobInstance().getId(),
                    execution.getId(),
                    execution.getStatus().name(),
                    steps.stream().mapToLong(s -> s.getReadCount()).sum(),
                    steps.stream().mapToLong(s -> s.getWriteCount()).sum(),
                    steps.stream().mapToLong(s -> s.getSkipCount()).sum(),
                    description);
        }
    }
}
