package pizza.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;

/**
 * Logs what the demo is about: where a run starts, which lines are skipped and the counters at
 * the end.
 */
class OrderImportListener implements StepExecutionListener, SkipListener<OrderImportLine, OrderImportLine> {

    private static final Logger LOG = LoggerFactory.getLogger(OrderImportListener.class);

    @Override
    public void beforeStep(StepExecution stepExecution) {
        // on a restart, the execution context of the failed run is handed over
        int alreadyRead = stepExecution.getExecutionContext().getInt("orderImportReader.read.count", 0);
        if (alreadyRead > 0) {
            LOG.info("Restart: continuing after {} lines already committed", alreadyRead);
        }
    }

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException e) {
            LOG.warn("Skipped line {}: '{}' ({})", e.getLineNumber(), e.getInput(), e.getCause().getMessage());
        } else {
            LOG.warn("Skipped unreadable line: {}", t.getMessage());
        }
    }

    @Override
    public void onSkipInProcess(OrderImportLine line, Throwable t) {
        LOG.warn("Skipped {}: {}", line, t.getMessage());
    }

    @Override
    public void onSkipInWrite(OrderImportLine line, Throwable t) {
        LOG.warn("Skipped on write {}: {}", line, t.getMessage());
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        LOG.info("{}: read {}, written {}, skipped {}, commits {}, rollbacks {}",
                stepExecution.getStatus(), stepExecution.getReadCount(), stepExecution.getWriteCount(),
                stepExecution.getSkipCount(), stepExecution.getCommitCount(), stepExecution.getRollbackCount());
        return stepExecution.getExitStatus();
    }
}
