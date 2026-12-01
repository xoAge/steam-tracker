package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.domain.TrackedAppInfo;

/** DTO ответа: игра из каталога.*/
public record TrackedAppResponse(int appId, String name, boolean enabled) {

    static TrackedAppResponse from(TrackedAppInfo info) {
        return new TrackedAppResponse(info.appId(), info.name(), info.enabled());
    }
}
