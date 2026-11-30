package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import io.github.xoage.steamtracker.resilience.CircuitBreaker;
import io.github.xoage.steamtracker.resilience.CircuitBreakerProperties;
import io.github.xoage.steamtracker.resilience.ExponentialJitterBackoff;
import io.github.xoage.steamtracker.resilience.Retrier;
import io.github.xoage.steamtracker.resilience.RetryProperties;
import io.github.xoage.steamtracker.resilience.ThreadSleeper;
import java.time.Clock;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**Охранники вызовов Steam: circuit breaker снаружи, ретраи внутри.*/
@Configuration
@EnableConfigurationProperties({RetryProperties.class, CircuitBreakerProperties.class})
public class ResilienceConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CallGuard steamApiGuard(RetryProperties retry, CircuitBreakerProperties breaker, Clock clock) {
        return newGuard(retry, breaker, clock);
    }

    @Bean
    CallGuard steamStoreGuard(RetryProperties retry, CircuitBreakerProperties breaker, Clock clock) {
        return newGuard(retry, breaker, clock);
    }

    private static CallGuard newGuard(RetryProperties retry, CircuitBreakerProperties breaker, Clock clock) {
        return CallGuard.chain(newBreaker(breaker, clock), newRetrier(retry));
    }

    private static CircuitBreaker newBreaker(CircuitBreakerProperties props, Clock clock) {
        return new CircuitBreaker(props.failureThreshold(), props.openDuration(), clock,
                ResilienceConfig::countsAsFailure);
    }

    private static Retrier newRetrier(RetryProperties props) {
        return new Retrier(props.maxAttempts(), props.maxDelay(),
                new ExponentialJitterBackoff(props.initialDelay(), props.maxDelay(),
                        () -> ThreadLocalRandom.current().nextDouble()),
                new ThreadSleeper());
    }

    /** Наш собственный лимит запросов не говорит о Steam. */
    private static boolean countsAsFailure(RuntimeException error) {
        return !(error instanceof RateLimitExceededException);
    }
}