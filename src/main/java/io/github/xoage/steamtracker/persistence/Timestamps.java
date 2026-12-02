package io.github.xoage.steamtracker.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Преобразования времени между Instant и типами PostgreSQL-драйвера.*/
final class Timestamps {

    private Timestamps() {
    }

    /** Драйвер не принимает Instant напрямую, поэтому передаём OffsetDateTime в UTC.*/
    static OffsetDateTime toDb(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }

    static Instant fromDb(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, OffsetDateTime.class).toInstant();
    }
}