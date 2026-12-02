package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.history.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/apps/{appId}")
@Tag(name = "История", description = "Собранные снимки онлайна и цен")
public class HistoryController {

    private static final String LIMIT_HELP = "Сколько точек вернуть, от 1 до 1000 (иначе значение приводится к границе)";

    private final HistoryService service;

    public HistoryController(HistoryService service) {
        this.service = service;
    }

    @GetMapping("/players")
    @Operation(summary = "История онлайна", description = "Новые снимки первыми")
    public List<PlayersPointResponse> players(
            @PathVariable int appId,
            @Parameter(description = LIMIT_HELP) @RequestParam(defaultValue = Limit.DEFAULT) int limit) {
        return service.players(appId, Limit.clamp(limit)).stream().map(PlayersPointResponse::from).toList();
    }

    @GetMapping("/prices")
    @Operation(summary = "История цен и скидок",
            description = "Новые снимки первыми. Суммы в минимальных единицах валюты: 359900 это 3599 руб.")
    public List<PricePointResponse> prices(
            @PathVariable int appId,
            @Parameter(description = LIMIT_HELP) @RequestParam(defaultValue = Limit.DEFAULT) int limit) {
        return service.prices(appId, Limit.clamp(limit)).stream().map(PricePointResponse::from).toList();
    }
}