package com.jk.explore.infra.resilience4j;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class WeatherOfficeTest {

    private final WeatherOffice office = new WeatherOffice();

    @Test
    void aRetryGivesUpAfterItsLastAttempt() {
        office.failsNext(5);
        Retry retry = Retry.of("r", RetryConfig.custom().maxAttempts(3).waitDuration(Duration.ofMillis(1)).build());
        assertThrows(WeatherOffice.NoAnswer.class, () -> retry.executeSupplier(office::forecast));
        assertEquals(3, office.calls());
    }

    @Test
    void anOpenSwitchboardNeverReachesTheOffice() {
        CircuitBreaker breaker = CircuitBreaker.ofDefaults("b");
        breaker.transitionToOpenState();
        assertThrows(CallNotPermittedException.class, () -> breaker.executeSupplier(office::forecast));
        assertEquals(0, office.calls());
    }
}
