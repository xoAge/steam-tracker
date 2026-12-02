package io.github.xoage.steamtracker.domain;

import java.util.function.Supplier;

/** Порт: обёртка вокруг вызова (ретраи, breaker, лимит).*/
@FunctionalInterface
public interface CallGuard {

    <T> T execute(Supplier<T> action);

    static CallGuard chain(CallGuard outer, CallGuard inner) {
        return new CallGuard() {
            @Override
            public <T> T execute(Supplier<T> action) {
                return outer.execute(() -> inner.execute(action));
            }
        };
    }
}