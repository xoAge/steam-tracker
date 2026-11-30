-- Найденные всплески. Одна строка на игру, метрику и момент снимка.
CREATE TABLE spike_event (
    id         BIGSERIAL        PRIMARY KEY,
    app_id     INTEGER          NOT NULL REFERENCES tracked_app (app_id) ON DELETE CASCADE,
    metric     TEXT             NOT NULL,
    ts         TIMESTAMPTZ      NOT NULL,
    value      DOUBLE PRECISION NOT NULL,
    mean       DOUBLE PRECISION NOT NULL,
    std        DOUBLE PRECISION NOT NULL,
    z_score    DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ      NOT NULL DEFAULT now(),
    UNIQUE (app_id, metric, ts)
);

CREATE INDEX idx_spike_event_ts ON spike_event (ts DESC);