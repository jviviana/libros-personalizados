package com.proyecto.libros.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

// Cliente HTTP y Circuit Breaker para hablar con generador-service.
@Configuration
public class GeneradorConfig {

    @Bean
    public RestClient generadorRestClient(@Value("${generador.url}") String url) {
        // Tiempos cortos: si el generador no responde, el libro queda en ERROR_GENERACION
        // en vez de dejar al usuario esperando.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    // Estados del Circuit Breaker:
    // CERRADO  -> las llamadas pasan normal.
    // ABIERTO  -> si fallan al menos la mitad de las últimas 5 llamadas (mínimo 3), deja de
    //             llamar al generador durante 20 segundos y falla de inmediato.
    // SEMIABIERTO -> pasados los 20 segundos deja pasar 1 llamada de prueba; si sale bien, se cierra.
    @Bean
    public CircuitBreaker generadorCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(20))
                .permittedNumberOfCallsInHalfOpenState(1)
                .build();
        return CircuitBreaker.of("generador", config);
    }
}
