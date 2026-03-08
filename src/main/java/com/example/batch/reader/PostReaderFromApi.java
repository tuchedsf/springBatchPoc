package com.example.batch.reader;

import java.time.Duration;
import java.util.List;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import reactor.util.retry.Retry;

import com.example.batch.model.Post;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@StepScope // nova instância por execução de Step
public class PostReaderFromApi implements ItemReader<Post> {

    private static final String API_URL = "https://jsonplaceholder.typicode.com/posts";

    private final WebClient webClient;
    private List<Post> posts; // lista em memória da página atual
    private int indice = 0; // ponteiro de leitura na página atual
    private int page = 1; // página atual da API
    private final int limit = 10; // limite de itens por página
    private boolean exhausted = false; // flag para indicar fim dos registros

    public PostReaderFromApi(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public Post read() {

        if (exhausted) {
            return null;
        }

        // Carrega a lista se for a PRIMEIRA chamada ou se terminou a página atual
        if (posts == null || indice >= posts.size()) {
            log.info("📡 Chamando API: {}?_page={}&_limit={}", API_URL, page, limit);

            posts = webClient
                    .get()
                    .uri(API_URL + "?_page={page}&_limit={limit}", page, limit)
                    .retrieve()
                    .bodyToFlux(Post.class) // desserializa JSON → Post
                    .collectList()
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                            .filter(throwable -> throwable instanceof WebClientResponseException &&
                                    ((WebClientResponseException) throwable).getStatusCode().is5xxServerError()))
                    .block(); // bloqueia até receber tudo

            log.info("✅ Recebidos {} posts da API (Página {})", posts != null ? posts.size() : 0, page);

            // Verifica se a API retornou uma lista vazia, indicando o fim dos registros
            if (posts == null || posts.isEmpty()) {
                exhausted = true;
                return null;
            }

            // Prepara para ler a nova página
            indice = 0;
            page++;
        }

        return posts.get(indice++);
    }
}