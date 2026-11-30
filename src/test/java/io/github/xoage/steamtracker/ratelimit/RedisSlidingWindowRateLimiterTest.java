package io.github.xoage.steamtracker.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.RateLimitDecision;
import io.github.xoage.steamtracker.support.RedisTestSupport;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

class RedisSlidingWindowRateLimiterTest {

    private final StringRedisTemplate redis = RedisTestSupport.newTemplate();

    private RedisSlidingWindowRateLimiter limiter(String key, int limit, Duration window) {
        return new RedisSlidingWindowRateLimiter(redis, key, limit, window);
    }

    private static String uniqueKey() {
        return "test:rate:" + UUID.randomUUID();
    }

    @Test
    void allowsUpToLimitAndReportsRemaining() {
        var limiter = limiter(uniqueKey(), 3, Duration.ofMinutes(1));

        assertThat(limiter.tryAcquire()).isEqualTo(new RateLimitDecision.Allowed(2));
        assertThat(limiter.tryAcquire()).isEqualTo(new RateLimitDecision.Allowed(1));
        assertThat(limiter.tryAcquire()).isEqualTo(new RateLimitDecision.Allowed(0));
    }

    @Test
    void rejectsOverLimitWithRetryAfter() {
        var limiter = limiter(uniqueKey(), 1, Duration.ofMinutes(1));
        limiter.tryAcquire();

        assertThat(limiter.tryAcquire()).isInstanceOfSatisfying(RateLimitDecision.Rejected.class,
                rejected -> assertThat(rejected.retryAfter())
                        .isPositive()
                        .isLessThanOrEqualTo(Duration.ofMinutes(1)));
    }

    @Test
    void allowsAgainAfterWindowPasses() throws InterruptedException {
        var limiter = limiter(uniqueKey(), 1, Duration.ofMillis(300));
        limiter.tryAcquire();
        assertThat(limiter.tryAcquire()).isInstanceOf(RateLimitDecision.Rejected.class);

        Thread.sleep(450);

        assertThat(limiter.tryAcquire()).isInstanceOf(RateLimitDecision.Allowed.class);
    }

    @Test
    void setsTtlOnKey() {
        String key = uniqueKey();

        limiter(key, 5, Duration.ofMinutes(1)).tryAcquire();

        assertThat(redis.getExpire(key, TimeUnit.MILLISECONDS)).isPositive();
    }

    @Test
    void neverExceedsLimitUnderConcurrency() {
        var limiter = limiter(uniqueKey(), 10, Duration.ofMinutes(1));
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<CompletableFuture<RateLimitDecision>> futures = IntStream.range(0, 50)
                    .mapToObj(i -> CompletableFuture.supplyAsync(limiter::tryAcquire, pool))
                    .toList();

            long allowed = futures.stream()
                    .map(CompletableFuture::join)
                    .filter(RateLimitDecision.Allowed.class::isInstance)
                    .count();

            assertThat(allowed).isEqualTo(10);
        } finally {
            pool.shutdown();
        }
    }
}