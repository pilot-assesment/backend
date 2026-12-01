package com.flightline.catalogue;

import com.flightline.catalogue.dto.*;
import com.flightline.catalogue.entity.Exercise;
import com.flightline.catalogue.repository.*;
import com.flightline.config.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogueService {
    private final StageRepository stages;
    private final ExerciseRepository exercises;
    private final ExerciseModeRepository modes;
    private final ExerciseConfigurationRepository configurations;
    private final ConfigurationValidator validator;
    public CatalogueService(StageRepository stages, ExerciseRepository exercises, ExerciseModeRepository modes,
            ExerciseConfigurationRepository configurations, ConfigurationValidator validator) {
        this.stages = stages; this.exercises = exercises; this.modes = modes;
        this.configurations = configurations; this.validator = validator;
    }
    public List<StageDto> stages() { return stages.findAllByOrderByDisplayOrderAsc().stream().map(StageDto::from).toList(); }
    public StageDto stage(String slug) {
        return StageDto.from(stages.findBySlug(slug).orElseThrow(() -> new NotFoundException("Stage not found.")));
    }
    public List<ExerciseDto> exercises(String stageSlug) {
        stage(stageSlug);
        return exercises.findByStage_SlugOrderByDisplayOrderAsc(stageSlug).stream().map(ExerciseDto::from).toList();
    }
    public ExerciseDto exercise(String stageSlug, String exerciseSlug) { return ExerciseDto.from(findExercise(stageSlug, exerciseSlug)); }
    public List<ModeDto> modes(String stageSlug, String exerciseSlug) {
        return modes.findByExercise_IdOrderByDisplayOrderAsc(findExercise(stageSlug, exerciseSlug).getId()).stream().map(ModeDto::from).toList();
    }
    public Object configuration(String stageSlug, String exerciseSlug) {
        var exercise = findExercise(stageSlug, exerciseSlug);
        if (!"available".equals(exercise.getStatus())) throw new NotFoundException("This exercise is not available yet.");
        var configuration = configurations.findFirstByExercise_IdOrderByVersionDesc(exercise.getId())
                .orElseThrow(() -> new NotFoundException("No configuration is available for this exercise."));
        Object parsed = validator.parseAny(configuration.getConfigurationJson(), configuration.getVersion());
        if (parsed instanceof StageTwoConfiguration stageTwo && !exerciseSlug.equals(stageTwo.contentId()))
            throw new InvalidConfigurationException("Stage 2 configuration belongs to another exercise.");
        if (parsed instanceof AssessmentConfiguration assessment && !exerciseSlug.equals(assessment.contentId()))
            throw new InvalidConfigurationException("Assessment configuration belongs to another exercise.");
        return parsed;
    }
    private Exercise findExercise(String stageSlug, String exerciseSlug) {
        return exercises.findByStage_SlugAndSlug(stageSlug, exerciseSlug).orElseThrow(() -> new NotFoundException("Exercise not found in this stage."));
    }
}
