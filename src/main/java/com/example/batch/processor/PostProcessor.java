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

        // Valida: se post estiver sem título ou corpo, salva como INVALIDO em vez de
        // descartar
        if (StringUtils.isBlank(post.getTitle())
                || StringUtils.isBlank(post.getBody())) {
            log.warn("Post {} importado com dados faltando (inválido)", post.getId());
            post.setStatus("INVALIDO");
            post.setImportadoEm(LocalDateTime.now());
            return post;
        }

        // Transforma: capitaliza o título e limita a 200 chars
        String tituloLimpo = WordUtils.capitalize(
                StringUtils.abbreviate(post.getTitle(), 200));
        post.setTitle(tituloLimpo);

        // Enriquece com metadados
        post.setStatus("VALIDO");
        post.setImportadoEm(LocalDateTime.now());
        return post;
    }
}