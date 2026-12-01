package com.flightline.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record HandEyeConfiguration(
        @JsonProperty(required = true) @Min(2) @Max(2) int schemaVersion,
        @JsonProperty(required = true) @Min(1) int version,
        @JsonProperty(required = true) @Min(7) @Max(7) int segmentCount,
        @JsonProperty(required = true) @Min(30) @Max(30) int segmentDuration,
        @JsonProperty(required = true) @NotNull @Size(min = 7, max = 7) List<@NotNull @Min(0) @Max(6) Integer> targetSequence,
        @JsonProperty(required = true) @NotNull @Valid Physics physics,
        @JsonProperty(required = true) @NotNull @Valid Concentration concentration) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Physics(
            @JsonProperty(required = true) @Min(60) @Max(240) int fixedStepHz,
            @JsonProperty(required = true) @DecimalMin("7") @DecimalMax("30") double boardLength,
            @JsonProperty(required = true) @DecimalMin("0.1") @DecimalMax("2") double ballRadius,
            @JsonProperty(required = true) @DecimalMin("1") @DecimalMax("30") double gravity,
            @JsonProperty(required = true) @DecimalMin("0.1") @DecimalMax("1") double rollingFactor,
            @JsonProperty(required = true) @DecimalMin("0") @DecimalMax("5") double ballFriction,
            @JsonProperty(required = true) @DecimalMin("0.1") @DecimalMax("20") double boardDamping,
            @JsonProperty(required = true) @DecimalMin("0.01") @DecimalMax("2") double playerImpulse,
            @JsonProperty(required = true) @DecimalMin("0") @DecimalMax("5") double ballTorqueInfluence,
            // Compatibility-only; current browser physics ignores this retired limit.
            @DecimalMin("0.05") @DecimalMax("0.7") Double maxBoardAngle,
            @JsonProperty(required = true) @DecimalMin("0.1") @DecimalMax("5") double maxAngularVelocity,
            @JsonProperty(required = true) @DecimalMin("0.5") @DecimalMax("8") double dropHeight,
            @DecimalMin("0") @DecimalMax("1") Double ballRestitution) { }
    public record StimulusSettings(
            @JsonProperty(required = true) @DecimalMin("0.25") @DecimalMax("20") double intervalMin,
            @JsonProperty(required = true) @DecimalMin("0.25") @DecimalMax("30") double intervalMax,
            @JsonProperty(required = true) @DecimalMin("0.25") @DecimalMax("10") double visibleFor,
            @JsonProperty(required = true) @DecimalMin("0.25") @DecimalMax("10") double responseLimit) { }
    public record ColorWeights(
            @JsonProperty(required = true) @DecimalMin("0") @DecimalMax("100") double red,
            @JsonProperty(required = true) @DecimalMin("0") @DecimalMax("100") double green,
            @JsonProperty(required = true) @DecimalMin("0") @DecimalMax("100") double blue) { }
    public record Concentration(
            @JsonProperty(required = true) @Min(1) @Max(10) int defaultDifficulty,
            @JsonProperty(required = true) @NotNull @Valid StimulusSettings slow,
            @JsonProperty(required = true) @NotNull @Valid StimulusSettings fast,
            @JsonProperty(required = true) @DecimalMin("0") @DecimalMax("1") double leftProbability,
            @JsonProperty(required = true) @NotNull @Valid ColorWeights colorWeights) { }
}
