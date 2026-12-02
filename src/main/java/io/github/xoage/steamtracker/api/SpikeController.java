package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.history.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/spikes")
@Tag(name = "Всплески", description = "Найденные всплески онлайна (z-score)")
public class SpikeController {

    private final HistoryService service;

    public SpikeController(HistoryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Последние всплески", description = "Новые первыми, можно отфильтровать по игре")
    public List<SpikeResponse> latest(
            @Parameter(description = "Только всплески этой игры") @RequestParam(required = false) Integer appId,
            @Parameter(description = "Сколько всплесков вернуть, от 1 до 1000")
            @RequestParam(defaultValue = Limit.DEFAULT) int limit) {
        return service.spikes(appId, Limit.clamp(limit)).stream().map(SpikeResponse::from).toList();
    }
}