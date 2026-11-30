package com.proyecto.libros.client;

import com.proyecto.libros.dto.CapituloDto;
import com.proyecto.libros.dto.GeneracionRequest;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

// Llama a POST /api/generador/capitulos pasando por el Circuit Breaker.
// Si el generador está caído, lento o el circuito está abierto, lanza una excepción
// y LibroService deja el libro en ERROR_GENERACION.
@Component
public class GeneradorClient {

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    public GeneradorClient(RestClient generadorRestClient, CircuitBreaker generadorCircuitBreaker) {
        this.restClient = generadorRestClient;
        this.circuitBreaker = generadorCircuitBreaker;
    }

    public List<CapituloDto> generar(GeneracionRequest req) {
        return circuitBreaker.executeSupplier(() -> restClient.post()
                .uri("/api/generador/capitulos")
                .body(req)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CapituloDto>>() {
                }));
    }
}
