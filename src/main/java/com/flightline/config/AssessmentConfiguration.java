package com.flightline.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AssessmentConfiguration(
        @JsonProperty(required = true) int schemaVersion,
        @JsonProperty(required = true) int version,
        @JsonProperty(required = true) String exerciseType,
        @JsonProperty(required = true) String contentId,
        @JsonProperty(required = true) int questionCount,
        @JsonProperty(required = true) int totalSeconds,
        @JsonProperty(required = true) int prepareSeconds,
        @JsonProperty(required = true) int exposureSeconds,
        @JsonProperty(required = true) int answerSeconds,
        @JsonProperty(required = true) int readingSeconds) {
    public void validate(int recordVersion) {
        int[] expected = switch (contentId == null ? "" : contentId) {
            case "mental-arithmetic" -> new int[]{20,1200,2,0,20,0};
            case "concentration" -> new int[]{150,540,0,0,0,0};
            case "analytical-thinking" -> new int[]{25,600,0,0,0,0};
            case "spatial-orientation-ii" -> new int[]{50,600,0,0,0,0};
            case "spatial-orientation-iii" -> new int[]{20,600,2,0,0,0};
            case "acoustic-memory" -> new int[]{20,1800,2,0,0,0};
            case "visual-perception" -> new int[]{30,900,4,5,0,0};
            case "english-vocabulary", "english-grammar" -> new int[]{20,240,0,0,0,0};
            case "english-comprehension" -> new int[]{5,0,0,0,30,90};
            case "mathematics-logics" -> new int[]{11,2100,0,0,0,0};
            case "physics" -> new int[]{15,2400,0,0,0,0};
            default -> throw new InvalidConfigurationException("Unknown assessment content.");
        };
        if (schemaVersion != 1 || version < 1 || version != recordVersion || !"assessment".equals(exerciseType)
                || !java.util.Arrays.equals(expected, new int[]{questionCount,totalSeconds,prepareSeconds,exposureSeconds,answerSeconds,readingSeconds}))
            throw new InvalidConfigurationException("Assessment configuration does not match its rules.");
    }
}
