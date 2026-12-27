package com.jk.explore.infra.springcloudgateway;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/** The one address of the music school, and its rules. */
@SpringBootConfiguration
@EnableAutoConfiguration
public class SchoolGateway {

    @Bean
    RouteLocator routes(RouteLocatorBuilder routes, @Value("${lessons}") String lessons, @Value("${teachers}") String teachers,
            @Value("${payments}") String payments) {
        return routes.routes()
                .route("lessons", r -> r.path("/lessons/**")
                        .filters(f -> f.retry(c -> c.setRetries(2).setMethods(HttpMethod.GET).setStatuses(HttpStatus.SERVICE_UNAVAILABLE)))
                        .uri(lessons))
                .route("teachers", r -> r.path("/teachers/**").uri(teachers))
                .route("old address", r -> r.path("/staff/**")
                        .filters(f -> f.rewritePath("/staff/(?<name>.*)", "/teachers/${name}")).uri(teachers))
                .route("payments", r -> r.path("/payments/**")
                        .filters(f -> f.circuitBreaker(c -> c.setName("payments").setFallbackUri("forward:/please-wait")
                                .addStatusCode("500")))
                        .uri(payments))
                .build();
    }

    /** Four calls, half of them bad, and the breaker opens for a minute. */
    @Bean
    Customizer<ReactiveResilience4JCircuitBreakerFactory> breaker() {
        return factory -> factory.configure(b -> b.circuitBreakerConfig(io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.custom()
                .slidingWindowSize(4).minimumNumberOfCalls(4).failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMinutes(1)).build()), "payments");
    }

    @Bean
    RouterFunction<ServerResponse> pleaseWait() {
        return RouterFunctions.route().GET("/please-wait",
                request -> ServerResponse.ok().bodyValue("Payments take a short break. Your lesson is safe.")).build();
    }

    /** Our own rule: every request gets a number on its way in. */
    @Bean
    GlobalFilter numbering() {
        AtomicInteger number = new AtomicInteger();
        return (exchange, chain) -> chain.filter(exchange.mutate()
                .request(r -> r.header("X-Request-Number", String.valueOf(number.incrementAndGet()))).build());
    }
}
