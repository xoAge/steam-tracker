package io.github.xoage.steamtracker.domain;

import java.time.Duration;

/** Маркер временного сбоя. */
public interface TransientFailure {

    Duration retryAfter();
}