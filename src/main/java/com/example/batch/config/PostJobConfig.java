package com.example.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.batch.model.Post;
import com.example.batch.processor.PostProcessor;
import com.example.batch.reader.PostReaderFromApi;
import com.example.batch.writer.PostEstatisticaWriter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableScheduling
public class PostJobConfig {

    @Autowired
    private JobLauncher jobLauncher;
    @Autowired
    private PostReaderFromApi postReader;
    @Autowired
    private PostProcessor postProcessor;
    @Autowired
    private ApplicationContext applicationContext;

    @Bean
    public Step importarPostsStep(
            JobRepository repo,
            PlatformTransactionManager txm,
            JdbcBatchItemWriter<Post> writer) {
            System.out.println("processando processando");
        return new StepBuilder("importarPostsStep", repo)
                .<Post, Post>chunk(10, txm) // commit a cada 10 posts
                .reader(postReader)
                .processor(postProcessor)
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class).skipLimit(5) // tolera até 5 erros
                .build();
    }

    @Bean
    public Step gerarEstatisticasStep(JobRepository repo, PlatformTransactionManager txm,
            PostEstatisticaWriter postEstatisticaWriter) {
        return new StepBuilder("gerarEstatisticasStep", repo)
                .tasklet(postEstatisticaWriter, txm)
                .build();
    }

    @Bean
    public Job importarPostsJob(JobRepository repo, Step importarPostsStep, Step gerarEstatisticasStep) {
        return new JobBuilder("importarPostsJob", repo)
                .listener(new JobExecutionListener() {
                    public void afterJob(JobExecution je) {
                        je.getStepExecutions().forEach(s -> log.info("📊 [{}] Lidos: {} | Escritos: {} | Pulados: {}",
                                s.getStepName(), s.getReadCount(), s.getWriteCount(), s.getSkipCount()));
                    }
                })
                .start(importarPostsStep)
                .next(gerarEstatisticasStep)
                .build();
    }

    // ✅ Executa automaticamente a cada hora
    // @Scheduled(cron = "0 0 * * * ?")
    @Scheduled(fixedDelay = 1000 * 60 * 1) // 1 minuto
    public void agendarImportacao() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLong("ts", System.currentTimeMillis())
                .toJobParameters();
        jobLauncher.run(applicationContext.getBean("importarPostsJob", Job.class), params);
    }
}