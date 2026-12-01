package com.flightline.catalogue.repository;
import com.flightline.catalogue.entity.ExerciseMode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ExerciseModeRepository extends JpaRepository<ExerciseMode, Long> {
    List<ExerciseMode> findByExercise_IdOrderByDisplayOrderAsc(Long exerciseId);
}
