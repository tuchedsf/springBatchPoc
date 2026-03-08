package com.example.batch.writer;

import javax.sql.DataSource;

import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import com.example.batch.model.Post;

@Component
public class PostWriter {

    @Bean
    public JdbcBatchItemWriter<Post> postWriterJdbc(DataSource ds) {

        String sqlPostgre =  """
                INSERT INTO post (id, user_id, title, body, status, importado_em)
                VALUES (:id, :userId, :title, :body, :status, :importadoEm)
                ON CONFLICT (id) 
                DO UPDATE SET 
                    title       = EXCLUDED.title,
                    body = EXCLUDED.body,
                    status      = EXCLUDED.status,
                    importado_em = EXCLUDED.importado_em
                """;

        String sqlH2 = """
            MERGE INTO post (id, user_id, title, body, status, importado_em)
            KEY(id)
            VALUES (:id, :userId, :title, :body, :status, :importadoEm)
            """;

        return new JdbcBatchItemWriterBuilder<Post>()
            .dataSource(ds)
            .sql(sqlH2)
            .beanMapped()   // mapeia campos do objeto para :parametros
            .build();
    }
}
