package io.github.xoage.steamtracker.domain;

/** хранение найденных всплесков.*/
public interface SpikeRepository {

    void save(SpikeEvent event);
}