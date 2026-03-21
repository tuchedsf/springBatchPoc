package com.example.batch.writer;

import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class PostEstatisticaWriter implements Tasklet {

    private final JdbcTemplate jdbcTemplate;

    public PostEstatisticaWriter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        // Limpa dados anteriores
        jdbcTemplate.execute("TRUNCATE TABLE post_estatistica");

        // Insere estatísticas agrupadas
        String sql = """
                    INSERT INTO post_estatistica (user_id, total, validos, invalidos, data)
                    SELECT
                        user_id,
                        COUNT(*) as total,
                        SUM(CASE WHEN status = 'VALIDO' THEN 1 ELSE 0 END) as validos,
                        SUM(CASE WHEN status = 'INVALIDO' THEN 1 ELSE 0 END) as invalidos,
                        CURRENT_TIMESTAMP() as data
                    FROM post
                    GROUP BY user_id
                """;

        jdbcTemplate.update(sql);
        log.info("📊 Estatísticas geradas com sucesso (via PostEstatisticaWriter).");
        return RepeatStatus.FINISHED;
    }
}
