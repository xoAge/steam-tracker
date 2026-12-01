package io.github.xoage.steamtracker.support;

import io.github.xoage.steamtracker.domain.TrackedAppCatalog;
import io.github.xoage.steamtracker.domain.TrackedAppInfo;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Каталог в памяти для тестов без базы.*/
public class InMemoryTrackedAppCatalog implements TrackedAppCatalog {

    private final Map<Integer, TrackedAppInfo> apps = new TreeMap<>();

    @Override
    public TrackedAppInfo track(int appId, String name) {
        TrackedAppInfo info = new TrackedAppInfo(appId, name, true);
        apps.put(appId, info);
        return info;
    }

    @Override
    public List<TrackedAppInfo> findAll() {
        return List.copyOf(apps.values());
    }

    @Override
    public Optional<TrackedAppInfo> findById(int appId) {
        return Optional.ofNullable(apps.get(appId));
    }

    @Override
    public Optional<TrackedAppInfo> disable(int appId) {
        return Optional.ofNullable(apps.computeIfPresent(appId,
                (id, info) -> new TrackedAppInfo(id, info.name(), false)));
    }
}
