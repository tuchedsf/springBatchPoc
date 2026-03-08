package com.example.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
public class BatchController {

    @Autowired private JobLauncher jobLauncher;
    @Autowired private Job importarClientesJob;

    @PostMapping("/executar")
    public ResponseEntity<String> executar(
            @RequestParam String arquivo) throws Exception {

        JobParameters params = new JobParametersBuilder()
            .addString("arquivo", arquivo)
            .addLong("timestamp", System.currentTimeMillis()) // garante execução única
            .toJobParameters();

        JobExecution exec = jobLauncher.run(importarClientesJob, params);
        return ResponseEntity.ok("Job iniciado: " + exec.getId());
    }
}