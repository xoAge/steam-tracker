package io.github.xoage.steamtracker.resilience;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.Source;

/** Декоратор: выполняет запрос к источнику под охраной (breaker, ретраи, лимит).*/
public class GuardedSource<K, V> implements Source<K, V> {

    private final Source<K, V> delegate;
    private final CallGuard guard;

    public GuardedSource(Source<K, V> delegate, CallGuard guard) {
        this.delegate = delegate;
        this.guard = guard;
    }

    @Override
    public V get(K key) {
        return guard.execute(() -> delegate.get(key));
    }
}