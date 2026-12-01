package com.flightline.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StageTwoConfiguration(
        @JsonProperty(required=true) int schemaVersion,
        @JsonProperty(required=true) int version,
        @JsonProperty(required=true) String exerciseType,
        @JsonProperty(required=true) String contentId,
        @JsonProperty(required=true) int questionCount,
        @JsonProperty(required=true) int totalSeconds) {
    public void validate(int recordVersion) {
        int[] expected=switch(contentId==null?"":contentId) {
            case "personality" -> new int[]{326,0};
            case "flight-multitasking" -> new int[]{20,180};
            case "cognitive-foundation" -> new int[]{36,1800};
            case "motivation" -> new int[]{36,0};
            default -> throw new InvalidConfigurationException("Unknown Stage 2 content.");
        };
        if(schemaVersion!=1||version<1||version!=recordVersion||!"stage-two".equals(exerciseType)
                ||questionCount!=expected[0]||totalSeconds!=expected[1])
            throw new InvalidConfigurationException("Stage 2 configuration does not match its rules.");
    }
}
