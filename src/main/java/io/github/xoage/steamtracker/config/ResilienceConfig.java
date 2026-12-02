package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import io.github.xoage.steamtracker.domain.RateLimiter;
import io.github.xoage.steamtracker.resilience.CircuitBreaker;
import io.github.xoage.steamtracker.resilience.CircuitBreakerProperties;
import io.github.xoage.steamtracker.resilience.ExponentialJitterBackoff;
import io.github.xoage.steamtracker.resilience.Retrier;
import io.github.xoage.steamtracker.resilience.RetryProperties;
import io.github.xoage.steamtracker.resilience.ThreadSleeper;
import java.time.Clock;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**Охранники вызовов Steam: circuit breaker снаружи, затем ретраи, затем лимит запросов.*/
@Configuration
@EnableConfigurationProperties({RetryProperties.class, CircuitBreakerProperties.class})
public class ResilienceConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CallGuard steamApiGuard(RetryProperties retry, CircuitBreakerProperties breaker, Clock clock,
                            @Qualifier("steamApiRateLimiter") RateLimiter limiter) {
        return newGuard(retry, breaker, clock, limiter);
    }

    @Bean
    CallGuard steamStoreGuard(RetryProperties retry, CircuitBreakerProperties breaker, Clock clock,
                              @Qualifier("steamStoreRateLimiter") RateLimiter limiter) {
        return newGuard(retry, breaker, clock, limiter);
    }

    /** Лимит стоит внутри ретраев, поэтому каждая повторная попытка тоже считается в лимите.*/
    private static CallGuard newGuard(RetryProperties retry, CircuitBreakerProperties breaker,
                                      Clock clock, RateLimiter limiter) {
        return CallGuard.chain(newBreaker(breaker, clock),
                CallGuard.chain(newRetrier(retry), limiter.asGuard()));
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

    private static boolean countsAsFailure(RuntimeException error) {
        return !(error instanceof RateLimitExceededException);
    }
}