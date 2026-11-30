package io.github.xoage.steamtracker.cache;

public interface CacheCodec<T> {

    String encode(T value);

    /** Бросает RuntimeException, если строка не в нашем формате.*/
    T decode(String raw);
}