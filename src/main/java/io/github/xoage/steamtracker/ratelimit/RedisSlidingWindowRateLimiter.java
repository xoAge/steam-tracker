package io.github.xoage.steamtracker.ratelimit;

import io.github.xoage.steamtracker.domain.RateLimitDecision;
import io.github.xoage.steamtracker.domain.RateLimiter;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/** Скользящее окно на Redis.*/
@SuppressWarnings("rawtypes")
public class RedisSlidingWindowRateLimiter implements RateLimiter {

    private static final DefaultRedisScript<List> SCRIPT = buildScript();

    private final StringRedisTemplate redis;
    private final String key;
    private final int limit;
    private final Duration window;

    public RedisSlidingWindowRateLimiter(StringRedisTemplate redis, String key, int limit, Duration window) {
        this.redis = redis;
        this.key = key;
        this.limit = limit;
        this.window = window;
    }

    @Override
    public RateLimitDecision tryAcquire() {
        List<?> reply = redis.execute(SCRIPT, List.of(key),
                String.valueOf(limit), String.valueOf(window.toMillis()), UUID.randomUUID().toString());
        return toDecision(Objects.requireNonNull(reply, "Redis не вернул ответ скрипта"));
    }

    private static RateLimitDecision toDecision(List<?> reply) {
        boolean allowed = number(reply, 0) == 1L;
        return allowed
                ? new RateLimitDecision.Allowed(number(reply, 1))
                : new RateLimitDecision.Rejected(Duration.ofMillis(number(reply, 2)));
    }

    private static long number(List<?> reply, int index) {
        return ((Number) reply.get(index)).longValue();
    }

    private static DefaultRedisScript<List> buildScript() {
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/sliding_window.lua"));
        script.setResultType(List.class);
        return script;
    }
}