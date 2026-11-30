package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.cache.CacheProperties;
import io.github.xoage.steamtracker.cache.CachingPlayersSource;
import io.github.xoage.steamtracker.cache.CachingPriceSource;
import io.github.xoage.steamtracker.cache.RedisResponseCache;
import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.domain.RateLimiter;
import io.github.xoage.steamtracker.ratelimit.RateLimitProperties;
import io.github.xoage.steamtracker.ratelimit.RateLimitedPlayersSource;
import io.github.xoage.steamtracker.ratelimit.RateLimitedPriceSource;
import io.github.xoage.steamtracker.ratelimit.RedisSlidingWindowRateLimiter;
import io.github.xoage.steamtracker.resilience.GuardedPlayersSource;
import io.github.xoage.steamtracker.resilience.GuardedPriceSource;
import io.github.xoage.steamtracker.steam.SteamPlayersClient;
import io.github.xoage.steamtracker.steam.SteamPriceClient;
import io.github.xoage.steamtracker.steam.SteamStoreProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
Собирает цепочку декораторов: кеш - охранник (breaker, ретраи) - лимит - клиент Steam.
 */
@Configuration
@EnableConfigurationProperties({RateLimitProperties.class, CacheProperties.class})
public class SourcesConfig {

    @Bean
    RateLimiter steamApiRateLimiter(StringRedisTemplate redis, RateLimitProperties props) {
        return new RedisSlidingWindowRateLimiter(redis, "steam:rate:api",
                props.api().limit(), props.api().window());
    }

    @Bean
    RateLimiter steamStoreRateLimiter(StringRedisTemplate redis, RateLimitProperties props) {
        return new RedisSlidingWindowRateLimiter(redis, "steam:rate:store",
                props.store().limit(), props.store().window());
    }

    @Bean
    RedisResponseCache redisResponseCache(StringRedisTemplate redis) {
        return new RedisResponseCache(redis);
    }

    @Bean
    @Primary
    PlayersSource playersSource(SteamPlayersClient client,
                                @Qualifier("steamApiRateLimiter") RateLimiter limiter,
                                @Qualifier("steamApiGuard") CallGuard guard,
                                RedisResponseCache cache,
                                CacheProperties props) {
        PlayersSource limited = new RateLimitedPlayersSource(client, limiter);
        PlayersSource guarded = new GuardedPlayersSource(limited, guard);
        return new CachingPlayersSource(guarded, cache, props.playersTtl());
    }

    @Bean
    @Primary
    PriceSource priceSource(SteamPriceClient client,
                            @Qualifier("steamStoreRateLimiter") RateLimiter limiter,
                            @Qualifier("steamStoreGuard") CallGuard guard,
                            RedisResponseCache cache,
                            CacheProperties props,
                            SteamStoreProperties store) {
        PriceSource limited = new RateLimitedPriceSource(client, limiter);
        PriceSource guarded = new GuardedPriceSource(limited, guard);
        return new CachingPriceSource(guarded, cache, props.priceTtl(), store.countryCode());
    }
}