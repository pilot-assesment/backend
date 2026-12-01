package com.flightline.catalogue.dto;
import com.flightline.catalogue.entity.Exercise;
public record ExerciseDto(String slug, String title, String description, String exerciseType, int displayOrder, String status) {
    public static ExerciseDto from(Exercise value) { return new ExerciseDto(value.getSlug(), value.getTitle(), value.getDescription(), value.getExerciseType(), value.getDisplayOrder(), value.getStatus()); }
}
