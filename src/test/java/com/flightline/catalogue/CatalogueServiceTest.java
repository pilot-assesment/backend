package com.flightline.catalogue;

import com.flightline.catalogue.entity.Exercise;
import com.flightline.catalogue.repository.*;
import com.flightline.config.ConfigurationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogueServiceTest {
    final StageRepository stages = mock(StageRepository.class);
    final ExerciseRepository exercises = mock(ExerciseRepository.class);
    final ExerciseModeRepository modes = mock(ExerciseModeRepository.class);
    final ExerciseConfigurationRepository configurations = mock(ExerciseConfigurationRepository.class);
    final ConfigurationValidator validator = mock(ConfigurationValidator.class);
    CatalogueService service;
    @BeforeEach void setup() { service = new CatalogueService(stages, exercises, modes, configurations, validator); }
    @Test void missingStageIsNotAnEmptyExerciseList() {
        when(stages.findBySlug("99")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.exercises("99")).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(exercises);
    }
    @Test void exerciseLookupIsScopedToStage() {
        when(exercises.findByStage_SlugAndSlug("2", "hand-eye")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.exercise("2", "hand-eye")).isInstanceOf(NotFoundException.class);
        verify(exercises).findByStage_SlugAndSlug("2", "hand-eye");
    }
    @Test void comingSoonCannotSupplyAConfiguration() {
        var exercise = mock(Exercise.class);
        when(exercise.getStatus()).thenReturn("coming-soon");
        when(exercises.findByStage_SlugAndSlug("1", "memory")).thenReturn(Optional.of(exercise));
        assertThatThrownBy(() -> service.configuration("1", "memory")).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(configurations, validator);
    }
}
