package com.hedeore.cgl.frontend.message;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class BackendClient {
    private final RestClient restClient;

    public BackendClient(
            RestClient.Builder builder,
            @Value("${backend.base-url:http://localhost:8081}") String backendBaseUrl) {
        this.restClient = builder.baseUrl(backendBaseUrl).build();
    }

    public List<Message> getMessages() {
        return restClient.get()
                .uri("/api/messages")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
