package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.resilience.ExponentialJitterBackoff;
import io.github.xoage.steamtracker.resilience.Retrier;
import io.github.xoage.steamtracker.resilience.RetryProperties;
import io.github.xoage.steamtracker.resilience.ThreadSleeper;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Охранники вызовов Steam.*/
@Configuration
@EnableConfigurationProperties(RetryProperties.class)
public class ResilienceConfig {

    @Bean
    CallGuard steamApiGuard(RetryProperties retry) {
        return newGuard(retry);
    }

    @Bean
    CallGuard steamStoreGuard(RetryProperties retry) {
        return newGuard(retry);
    }

    private static CallGuard newGuard(RetryProperties retry) {
        return newRetrier(retry);
    }

    private static Retrier newRetrier(RetryProperties props) {
        return new Retrier(props.maxAttempts(), props.maxDelay(),
                new ExponentialJitterBackoff(props.initialDelay(), props.maxDelay(),
                        () -> ThreadLocalRandom.current().nextDouble()),
                new ThreadSleeper());
    }
}