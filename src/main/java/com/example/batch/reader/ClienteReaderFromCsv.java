package com.example.batch.reader;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;

import com.example.batch.model.Cliente;

@Configuration
public class ClienteReaderFromCsv {

    @Bean
    @StepScope
    public FlatFileItemReader<Cliente> clienteItemReader(
            @Value("#{jobParameters['arquivo']}") String arquivo) {

        // Define resource: fallback dummy resource if "arquivo" parameter is null
        // during context initialization
        org.springframework.core.io.Resource resource = (arquivo != null) ? new ClassPathResource(arquivo)
                : new ClassPathResource("clientes.csv");

        return new FlatFileItemReaderBuilder<Cliente>()
                .name("clienteItemReader")
                // .resource(new FileSystemResource(arquivo))
                .resource(resource)
                .delimited() // separado por virgula
                .names(new String[] { "id", "nome", "email", "saldo" })
                .linesToSkip(1) // pula a primeira linha
                .targetType(Cliente.class)
                .build();
    }
}
