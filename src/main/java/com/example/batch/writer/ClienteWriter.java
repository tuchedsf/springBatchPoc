package com.example.batch.writer;

import javax.sql.DataSource;

import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import com.example.batch.model.Cliente;

import jakarta.persistence.EntityManagerFactory;

@Component
public class ClienteWriter {

    @Bean
    public JpaItemWriter<Cliente> clienteWriterJpa(EntityManagerFactory emf) {
        return new JpaItemWriterBuilder<Cliente>()
                .entityManagerFactory(emf)
                .build();
    }

    // Alternativa com JDBC (mais performático para grandes volumes):
    @Bean
    public JdbcBatchItemWriter<Cliente> clienteWriterJdbc(DataSource ds) {
        return new JdbcBatchItemWriterBuilder<Cliente>()
                .sql("INSERT INTO cliente VALUES (:id, :nome, :email, :saldo, :status)")
                .dataSource(ds)
                .beanMapped()
                .build();
    }
}
