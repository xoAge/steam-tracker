package io.github.xoage.steamtracker.domain;

/** Обобщённый источник данных: ключ на входе, результат на выходе. Декораторы работают с ним.*/
@FunctionalInterface
public interface Source<K, V> {

    V get(K key);
}