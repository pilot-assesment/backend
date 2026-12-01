package com.flightline.catalogue.repository;
import com.flightline.catalogue.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByStage_SlugOrderByDisplayOrderAsc(String stageSlug);
    Optional<Exercise> findByStage_SlugAndSlug(String stageSlug, String slug);
}
