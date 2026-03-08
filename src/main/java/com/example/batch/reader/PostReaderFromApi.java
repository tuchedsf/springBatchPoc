package com.example.batch.reader;

import java.util.List;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.batch.model.Post;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@StepScope   // nova instância por execução de Step
public class PostReaderFromApi implements ItemReader<Post> {

    private static final String API_URL =
        "https://jsonplaceholder.typicode.com/posts";

    private final WebClient webClient;
    private List<Post> posts;      // lista em memória
    private int indice = 0;        // ponteiro de leitura

    public PostReaderFromApi(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public Post read() {

        // Carrega a lista na PRIMEIRA chamada (lazy loading)
        if (posts == null) {
            log.info("📡 Chamando API: {}", API_URL);

            posts = webClient
                .get()
                .uri(API_URL)
                .retrieve()
                .bodyToFlux(Post.class)  // desserializa JSON → Post
                .collectList()
                .block();               // bloqueia até receber tudo

            log.info("✅ Recebidos {} posts da API", posts.size());
        }

        // Retorna null quando acabar a lista (sinaliza fim ao Spring Batch)
        if (indice >= posts.size()) {
            return null;
        }

        return posts.get(indice++);
    }
}