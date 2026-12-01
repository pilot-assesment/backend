package com.flightline.catalogue.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exercise_modes", uniqueConstraints = @UniqueConstraint(columnNames = {"exercise_id", "slug"}))
public class ExerciseMode {
    @Id private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "exercise_id", nullable = false) private Exercise exercise;
    @Column(nullable = false, length = 64) private String slug;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 1000) private String description;
    @Column(name = "mode_type", nullable = false, length = 64) private String modeType;
    @Column(name = "display_order", nullable = false) private int displayOrder;
    @Column(nullable = false, length = 20) private String status;
    protected ExerciseMode() { }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getModeType() { return modeType; }
    public int getDisplayOrder() { return displayOrder; }
    public String getStatus() { return status; }
}
