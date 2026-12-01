package com.flightline.catalogue.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "exercise_configurations", uniqueConstraints = @UniqueConstraint(columnNames = {"exercise_id", "version"}))
public class ExerciseConfiguration {
    @Id private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "exercise_id", nullable = false) private Exercise exercise;
    @Column(name = "configuration_json", nullable = false, columnDefinition = "LONGTEXT") private String configurationJson;
    @Column(nullable = false) private int version;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    protected ExerciseConfiguration() { }
    public String getConfigurationJson() { return configurationJson; }
    public int getVersion() { return version; }
}
