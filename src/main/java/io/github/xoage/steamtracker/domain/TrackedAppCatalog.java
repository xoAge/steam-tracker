package io.github.xoage.steamtracker.domain;

import java.util.List;
import java.util.Optional;

/** Порт: управление списком отслеживаемых игр.*/
public interface TrackedAppCatalog {

    TrackedAppInfo track(int appId, String name);

    List<TrackedAppInfo> findAll();

    Optional<TrackedAppInfo> findById(int appId);

    Optional<TrackedAppInfo> disable(int appId);
}
