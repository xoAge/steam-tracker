package io.github.xoage.steamtracker.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.xoage.steamtracker.catalog.AppCatalogService;
import io.github.xoage.steamtracker.domain.PlayersPoint;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PricePoint;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeQueryRepository;
import io.github.xoage.steamtracker.history.HistoryService;
import io.github.xoage.steamtracker.support.InMemoryTrackedAppCatalog;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class HistoryControllersTest {

    private static final Instant TS = Instant.parse("2026-11-29T12:00:00Z");

    private final AtomicInteger requestedLimit = new AtomicInteger();
    private final AppCatalogService catalog = new AppCatalogService(new InMemoryTrackedAppCatalog());

    private final SpikeQueryRepository spikes = new SpikeQueryRepository() {
        @Override
        public List<SpikeEvent> latest(int limit) {
            requestedLimit.set(limit);
            return List.of(new SpikeEvent(730, "players", TS, 5000, 1000, 50, 80));
        }

        @Override
        public List<SpikeEvent> latestForApp(int appId, int limit) {
            requestedLimit.set(limit);
            return List.of();
        }
    };

    private final HistoryService history = new HistoryService(catalog,
            (appId, limit) -> {
                requestedLimit.set(limit);
                return List.of(new PlayersPoint(TS, 1234));
            },
            (appId, limit) -> List.of(new PricePoint(TS, new Price(359900, 179950, 50, "RUB"))),
            spikes);

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new HistoryController(history), new SpikeController(history))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    void returnsPlayersHistory() throws Exception {
        catalog.track(730, "CS2");

        mvc.perform(get("/apps/730/players"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ts").value("2026-11-29T12:00:00Z"))
                .andExpect(jsonPath("$[0].players").value(1234));
    }

    @Test
    void unknownAppHistoryIsNotFound() throws Exception {
        mvc.perform(get("/apps/999/players")).andExpect(status().isNotFound());
        mvc.perform(get("/apps/999/prices")).andExpect(status().isNotFound());
    }

    @Test
    void returnsPriceHistoryInMinorUnits() throws Exception {
        catalog.track(730, "CS2");

        mvc.perform(get("/apps/730/prices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].currency").value("RUB"))
                .andExpect(jsonPath("$[0].initialPrice").value(359900))
                .andExpect(jsonPath("$[0].finalPrice").value(179950))
                .andExpect(jsonPath("$[0].discountPercent").value(50));
    }

    @Test
    void defaultLimitIs100() throws Exception {
        catalog.track(730, "CS2");

        mvc.perform(get("/apps/730/players")).andExpect(status().isOk());

        assertThat(requestedLimit).hasValue(100);
    }

    @Test
    void hugeLimitIsClampedTo1000() throws Exception {
        catalog.track(730, "CS2");

        mvc.perform(get("/apps/730/players").param("limit", "99999")).andExpect(status().isOk());

        assertThat(requestedLimit).hasValue(1000);
    }

    @Test
    void zeroLimitIsRaisedToOne() throws Exception {
        catalog.track(730, "CS2");

        mvc.perform(get("/apps/730/players").param("limit", "0")).andExpect(status().isOk());

        assertThat(requestedLimit).hasValue(1);
    }

    @Test
    void returnsSpikes() throws Exception {
        mvc.perform(get("/spikes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].appId").value(730))
                .andExpect(jsonPath("$[0].zScore").value(80.0))
                .andExpect(jsonPath("$[0].metric").value("players"));
    }

    @Test
    void spikesCanBeFilteredByApp() throws Exception {
        mvc.perform(get("/spikes").param("appId", "570"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}