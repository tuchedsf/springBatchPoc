package com.example.batch.processor;

import java.time.LocalDateTime;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.WordUtils;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.example.batch.model.Post;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class PostProcessor implements ItemProcessor<Post, Post> {

    @Override
    public Post process(Post post) {

        // Valida: descarta posts sem título ou corpo
        if (StringUtils.isBlank(post.getTitle())
                || StringUtils.isBlank(post.getBody())) {
            log.warn("Post {} ignorado — campos obrigatórios vazios", post.getId());
            return null;  // null = pula este item
        }

        // Transforma: capitaliza o título e limita a 200 chars
        String tituloLimpo = WordUtils.capitalize(
            StringUtils.abbreviate(post.getTitle(), 200)
        );
        post.setTitle(tituloLimpo);

        // Enriquece com metadados
        post.setStatus("VALIDO");
        post.setImportadoEm(LocalDateTime.now());
        log.info("Post id {} ignorado", post.getId());
        return post;
    }
}