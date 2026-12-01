package com.flightline.catalogue.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exercises", uniqueConstraints = @UniqueConstraint(columnNames = {"stage_id", "slug"}))
public class Exercise {
    @Id private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "stage_id", nullable = false) private Stage stage;
    @Column(nullable = false, length = 64) private String slug;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 1000) private String description;
    @Column(name = "exercise_type", nullable = false, length = 64) private String exerciseType;
    @Column(name = "display_order", nullable = false) private int displayOrder;
    @Column(nullable = false, length = 20) private String status;
    protected Exercise() { }
    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getExerciseType() { return exerciseType; }
    public int getDisplayOrder() { return displayOrder; }
    public String getStatus() { return status; }
}
