package com.flightline.catalogue.repository;
import com.flightline.catalogue.entity.ExerciseConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface ExerciseConfigurationRepository extends JpaRepository<ExerciseConfiguration, Long> {
    Optional<ExerciseConfiguration> findFirstByExercise_IdOrderByVersionDesc(Long exerciseId);
    @Query("select configuration from ExerciseConfiguration configuration where configuration.version = "
            + "(select max(candidate.version) from ExerciseConfiguration candidate where candidate.exercise = configuration.exercise)")
    List<ExerciseConfiguration> findLatestForEachExercise();
}
