package com.flightline.catalogue;

import com.flightline.catalogue.dto.*;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/stages")
public class CatalogueController {
    private static final String SLUG = "[a-z0-9]+(?:-[a-z0-9]+)*";
    private final CatalogueService service;
    public CatalogueController(CatalogueService service) { this.service = service; }
    @GetMapping public List<StageDto> stages() { return service.stages(); }
    @GetMapping("/{stageSlug}") public StageDto stage(@PathVariable @Pattern(regexp = SLUG) String stageSlug) { return service.stage(stageSlug); }
    @GetMapping("/{stageSlug}/exercises") public List<ExerciseDto> exercises(@PathVariable @Pattern(regexp = SLUG) String stageSlug) { return service.exercises(stageSlug); }
    @GetMapping("/{stageSlug}/exercises/{exerciseSlug}") public ExerciseDto exercise(
            @PathVariable @Pattern(regexp = SLUG) String stageSlug, @PathVariable @Pattern(regexp = SLUG) String exerciseSlug) {
        return service.exercise(stageSlug, exerciseSlug);
    }
    @GetMapping("/{stageSlug}/exercises/{exerciseSlug}/modes") public List<ModeDto> modes(
            @PathVariable @Pattern(regexp = SLUG) String stageSlug, @PathVariable @Pattern(regexp = SLUG) String exerciseSlug) {
        return service.modes(stageSlug, exerciseSlug);
    }
    @GetMapping("/{stageSlug}/exercises/{exerciseSlug}/config") public Object configuration(
            @PathVariable @Pattern(regexp = SLUG) String stageSlug, @PathVariable @Pattern(regexp = SLUG) String exerciseSlug) {
        return service.configuration(stageSlug, exerciseSlug);
    }
}
