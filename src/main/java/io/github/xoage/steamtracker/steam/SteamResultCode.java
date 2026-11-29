package io.github.xoage.steamtracker.steam;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Известные коды поля result в ответах Steam. */
enum SteamResultCode {
    OK(1),
    NOT_FOUND(42);

    private static final Map<Integer, SteamResultCode> BY_VALUE = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(code -> code.value, Function.identity()));

    private final int value;

    SteamResultCode(int value) {
        this.value = value;
    }

    /** Неизвестный или отсутствующий код даёт пустой Optional. */
    static Optional<SteamResultCode> fromValue(Integer value) {
        return Optional.ofNullable(value).map(BY_VALUE::get);
    }
}

