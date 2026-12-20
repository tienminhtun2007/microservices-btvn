package org.example.appointmentservice.configs;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class CircuitBreakerEventConfig {
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @PostConstruct
    public void registerStateTransitionLogger() {
        circuitBreakerRegistry.circuitBreaker("doctorServiceCB")
                .getEventPublisher()
                .onStateTransition(event -> log.warn(">>> [CircuitBreaker] {} chuyển trạng thái: {}",
                        event.getCircuitBreakerName(), event.getStateTransition()));
    }
}
