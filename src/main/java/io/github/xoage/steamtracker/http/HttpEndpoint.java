package io.github.xoage.steamtracker.http;

import java.time.Duration;

/** Настройки HTTP-хоста: адрес и таймауты.*/
public interface HttpEndpoint {

    String baseUrl();

    Duration connectTimeout();

    Duration readTimeout();
}
