package com.flightline.catalogue.dto;
import com.flightline.catalogue.entity.Stage;
public record StageDto(String slug, String title, String description, int displayOrder, String status) {
    public static StageDto from(Stage value) { return new StageDto(value.getSlug(), value.getTitle(), value.getDescription(), value.getDisplayOrder(), value.getStatus()); }
}
