package com.flightline.catalogue.dto;
import com.flightline.catalogue.entity.ExerciseMode;
public record ModeDto(String slug, String title, String description, String modeType, int displayOrder, String status) {
    public static ModeDto from(ExerciseMode value) { return new ModeDto(value.getSlug(), value.getTitle(), value.getDescription(), value.getModeType(), value.getDisplayOrder(), value.getStatus()); }
}
