package io.github.xoage.steamtracker.domain;

import java.util.List;

/** список игр, которые нужно опрашивать.*/
public interface TrackedAppRepository {

    List<TrackedApp> findEnabled();
}