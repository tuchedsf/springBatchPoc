package com.example.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.validator.ValidationException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.batch.model.Cliente;
import com.example.batch.processor.ClienteProcessor;

@Configuration
public class ClienteJobConfig {

    @Bean
    public Step processarClientesStep(
            JobRepository jobRepository,
            PlatformTransactionManager txm,
            FlatFileItemReader<Cliente> reader,
            ClienteProcessor processor,
            JpaItemWriter<Cliente> writer) {

        return new StepBuilder("processarClientesStep", jobRepository)
                .<Cliente, Cliente>chunk(10, txm)
                .reader(reader)
                .processor(processor)
                .writer(writer)

                // SKIP: ignora esse tipo de exceção (máx 10 vezes)
                .faultTolerant()
                .skip(ValidationException.class)
                .skipLimit(10)

                // RETRY: tenta novamente em falha de rede (máx 3 vezes)
                .retry(TransientDataAccessException.class)
                .retryLimit(3)
                .build();
    }

    @Bean
    public Job importarClientesJob(
            JobRepository jobRepository,
            Step processarClientesStep) {
        return new JobBuilder("importarClientesJob", jobRepository)
                .start(processarClientesStep)
                .build();
    }

}
