package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.cache.CacheProperties;
import io.github.xoage.steamtracker.cache.CachingSource;
import io.github.xoage.steamtracker.cache.PlayersLookupCodec;
import io.github.xoage.steamtracker.cache.PriceLookupCodec;
import io.github.xoage.steamtracker.cache.RedisResponseCache;
import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.domain.RateLimiter;
import io.github.xoage.steamtracker.domain.Source;
import io.github.xoage.steamtracker.ratelimit.RateLimitProperties;
import io.github.xoage.steamtracker.ratelimit.RedisSlidingWindowRateLimiter;
import io.github.xoage.steamtracker.resilience.GuardedSource;
import io.github.xoage.steamtracker.steam.SteamPlayersClient;
import io.github.xoage.steamtracker.steam.SteamPriceClient;
import io.github.xoage.steamtracker.steam.SteamStoreProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;

/**Собирает цепочку: кеш - охранник (breaker, ретраи, лимит) - клиент Steam.*/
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
                                @Qualifier("steamApiGuard") CallGuard guard,
                                RedisResponseCache cache,
                                CacheProperties props) {
        Source<Integer, PlayersLookup> guarded = new GuardedSource<>(client::currentPlayers, guard);
        Source<Integer, PlayersLookup> cached = new CachingSource<>(guarded, cache, props.playersTtl(),
                appId -> "steam:cache:players:" + appId, new PlayersLookupCodec());
        return cached::get;
    }

    @Bean
    @Primary
    PriceSource priceSource(SteamPriceClient client,
                            @Qualifier("steamStoreGuard") CallGuard guard,
                            RedisResponseCache cache,
                            CacheProperties props,
                            SteamStoreProperties store) {
        Source<Integer, PriceLookup> guarded = new GuardedSource<>(client::currentPrice, guard);
        Source<Integer, PriceLookup> cached = new CachingSource<>(guarded, cache, props.priceTtl(),
                appId -> "steam:cache:price:" + store.countryCode() + ":" + appId, new PriceLookupCodec());
        return cached::get;
    }
}