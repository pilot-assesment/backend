package com.flightline.catalogue.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stages")
public class Stage {
    @Id private Long id;
    @Column(nullable = false, unique = true, length = 64) private String slug;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 1000) private String description;
    @Column(name = "display_order", nullable = false) private int displayOrder;
    @Column(nullable = false, length = 20) private String status;
    protected Stage() { }
    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getDisplayOrder() { return displayOrder; }
    public String getStatus() { return status; }
}
