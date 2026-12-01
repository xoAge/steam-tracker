package io.github.xoage.steamtracker.domain;

import java.time.Duration;

/** Порт: не чаще раза в период для ключа.*/
public interface Cooldown {

    boolean tryAcquire(String key, Duration ttl);

    void release(String key);
}
