package com.example.batch.config;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JobNotificationListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution je) {
        log.info("🚀 Iniciando Job: {}", je.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution je) {
        if (je.getStatus() == BatchStatus.COMPLETED) {
            log.info("✅ Job concluído! Itens: {}",
                    je.getStepExecutions().stream()
                            .mapToLong(StepExecution::getWriteCount)
                            .sum());
        } else {
            log.error("❌ Job falhou: {}", je.getStatus());
            // Enviar alerta, e-mail, etc.
        }
    }
}
