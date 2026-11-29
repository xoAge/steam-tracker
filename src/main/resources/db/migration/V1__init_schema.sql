-- Тракер игр
CREATE TABLE tracked_app (
    app_id     INTEGER     PRIMARY KEY,
    name       TEXT        NOT NULL,
    enabled    BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Цены
CREATE TABLE price_snapshot (
    app_id        INTEGER     NOT NULL REFERENCES tracked_app (app_id) ON DELETE CASCADE,
    ts            TIMESTAMPTZ NOT NULL,
    currency      CHAR(3)     NOT NULL,
    initial_price INTEGER     NOT NULL CHECK (initial_price >= 0),
    final_price   INTEGER     NOT NULL CHECK (final_price >= 0),
    discount_pct  SMALLINT    NOT NULL CHECK (discount_pct BETWEEN 0 AND 100),
    PRIMARY KEY (app_id, ts),
    CHECK (final_price <= initial_price)
);

-- Игроки
CREATE TABLE players_snapshot (
    app_id  INTEGER     NOT NULL REFERENCES tracked_app (app_id) ON DELETE CASCADE,
    ts      TIMESTAMPTZ NOT NULL,
    players INTEGER     NOT NULL CHECK (players >= 0),
    PRIMARY KEY (app_id, ts)
);
