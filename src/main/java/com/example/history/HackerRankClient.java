package com.example.history;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.core.ParameterizedTypeReference;

@Component
class HackerRankClient {
    private final RestClient http;

    HackerRankClient(@Value("${hackerrank.base-url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(8));

        http = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultStatusHandler(status -> status.value() != 200, (request, response) -> {
                    throw new RestClientException("Upstream request failed" + response.getStatusCode() + " URL: " + request.getURI());
                })
                .build();
    }

    List<Profile> profiles(String author) {
        Page<Profile> result = http.get().uri("/article_users?username={name}", author)
                                          .retrieve()
                                          .body(new ParameterizedTypeReference<>() {});
    validate(result,1);
    if (result.totalPages() > 1 || result.data().stream().anyMatch(p -> p.username() == null || p.username().isBlank())) {
        throw new InvalidPayloadException("Invalid username lookup for author: " + author);

    }
    return result.data();

    }

    Page<Article> articles(String author, int page) {
        Page<Article> result = http.get().uri("/articles?author={name}&page={page}", author, page)
                                          .retrieve()
                                          .body(new ParameterizedTypeReference<>() {});
        validate(result, page);
        return result;
    }

    private static void validate(Page<?> result, int expected) {
        if (result == null || result.page() == null || result.page() != expected || result.totalPages() == null || result.totalPages() < 0 ||
        result.data() == null || result.data().stream().anyMatch(Objects::isNull)) {
            throw new InvalidPayloadException("Missing or invalid page result");
        }
        if (result.data().isEmpty()) {
            if(expected !=1 || result.totalPages() > 1) {
                throw new InvalidPayloadException("Unexpected empty page result");
            }
        }
        else if (expected > result.totalPages()) {
            throw new InvalidPayloadException("Expected page exceeds total pages");
        }
    }
}