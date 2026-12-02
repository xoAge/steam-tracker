package io.github.xoage.steamtracker.support;

import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/** Один контейнер Redis на все тесты.*/
public final class RedisTestSupport {

    private static final int REDIS_PORT = 6379;
    public static final DockerImageName IMAGE = DockerImageName.parse("redis:7-alpine");

    private static final GenericContainer<?> REDIS = new GenericContainer<>(IMAGE).withExposedPorts(REDIS_PORT);

    static {
        REDIS.start();
    }

    private RedisTestSupport() {
    }

    public static StringRedisTemplate newTemplate() {
        return templateFor(REDIS.getHost(), REDIS.getMappedPort(REDIS_PORT));
    }

    public static StringRedisTemplate deadTemplate() {
        return templateFor("localhost", 1);
    }

    private static StringRedisTemplate templateFor(String host, int port) {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(host, port);
        factory.afterPropertiesSet();
        StringRedisTemplate template = new StringRedisTemplate(factory);
        template.afterPropertiesSet();
        return template;
    }
}