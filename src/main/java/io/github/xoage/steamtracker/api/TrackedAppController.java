package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.catalog.AppCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/apps")
@Tag(name = "Игры", description = "Список игр, за которыми следит трекер")
public class TrackedAppController {

    private final AppCatalogService service;

    public TrackedAppController(AppCatalogService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Начать отслеживание игры",
            description = "Если игра уже есть, обновляет название и снова включает отслеживание")
    public ResponseEntity<TrackedAppResponse> track(@Valid @RequestBody TrackAppRequest request) {
        TrackedAppResponse body = TrackedAppResponse.from(service.track(request.appId(), request.name()));
        return ResponseEntity.created(URI.create("/apps/" + body.appId())).body(body);
    }

    @GetMapping
    @Operation(summary = "Список всех игр, включая отключённые")
    public List<TrackedAppResponse> list() {
        return service.list().stream().map(TrackedAppResponse::from).toList();
    }

    @GetMapping("/{appId}")
    @Operation(summary = "Игра по идентификатору Steam")
    public TrackedAppResponse get(@PathVariable int appId) {
        return TrackedAppResponse.from(service.get(appId));
    }

    @DeleteMapping("/{appId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Прекратить отслеживание",
            description = "Игра отключается, собранная история остаётся")
    public void stop(@PathVariable int appId) {
        service.stopTracking(appId);
    }
}