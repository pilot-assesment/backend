package com.flightline.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class ConfigurationValidatorTest {
    private static ValidatorFactory factory;
    private ConfigurationValidator validator;
    private String json;
    @BeforeAll static void createValidator() { factory = Validation.buildDefaultValidatorFactory(); }
    @AfterAll static void closeValidator() { factory.close(); }
    @BeforeEach void setup() throws Exception {
        validator = new ConfigurationValidator(new ObjectMapper(), factory.getValidator());
        try (var stream = getClass().getResourceAsStream("/hand-eye-config.json")) { json = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8); }
    }
    @Test void acceptsSeedAndPreservesImmutableSequence() {
        var config = validator.parse(json, 4);
        assertThat(config.targetSequence()).containsExactly(3, 2, 4, 1, 5, 0, 6);
        assertThat(config.segmentDuration() * config.segmentCount()).isEqualTo(210);
        assertThat(config.concentration().defaultDifficulty()).isEqualTo(6);
        assertThat(config.schemaVersion()).isEqualTo(2);
        assertThat(config.version()).isEqualTo(4);
        assertThat(config.physics().playerImpulse()).isEqualTo(0.65);
        assertThat(config.physics().ballRadius()).isEqualTo(0.9);
        assertThat(config.physics().ballRestitution()).isEqualTo(0.45);
        assertThat(config.physics().maxBoardAngle()).isNull();
    }
    @Test void rejectsMalformedJson() { assertThatThrownBy(() -> validator.parse("not-json", 4)).isInstanceOf(InvalidConfigurationException.class); }
    @Test void rejectsUnknownFields() { assertInvalid(json.replace("\"version\": 4", "\"version\": 4, \"unexpected\": true")); }
    @Test void rejectsMissingPrimitive() { assertInvalid(json.replace("\"ballFriction\": 0.22,", "")); }
    @Test void rejectsWrongSequence() { assertInvalid(json.replace("[3,2,4,1,5,0,6]", "[0,1,2,3,4,5,6]")); }
    @Test void rejectsDifferentDuration() { assertInvalid(json.replace("\"segmentDuration\": 30", "\"segmentDuration\": 29")); }
    @Test void rejectsMismatchedDatabaseVersion() { assertThatThrownBy(() -> validator.parse(json, 5)).isInstanceOf(InvalidConfigurationException.class); }
    @Test void rejectsImpossibleBallSize() { assertInvalid(json.replace("\"ballRadius\": 0.9", "\"ballRadius\": 1.2")); }
    @Test void rejectsInvalidLegacyAngleWhenSupplied() { assertInvalid(json.replace("\"playerImpulse\": 0.65", "\"playerImpulse\": 0.65, \"maxBoardAngle\": 2")); }
    @Test void rejectsInvertedIntervals() { assertInvalid(json.replace("\"intervalMin\": 4", "\"intervalMin\": 7")); }
    @Test void rejectsInvisibleResponseWindow() { assertInvalid(json.replace("\"responseLimit\": 2.2", "\"responseLimit\": 3")); }
    @Test void rejectsDifficultyOutOfRange() { assertInvalid(json.replace("\"defaultDifficulty\": 6", "\"defaultDifficulty\": 11")); }
    @Test void rejectsEmptyColorDistribution() { assertInvalid(json.replace("\"red\": 1", "\"red\": 0").replace("\"green\": 1", "\"green\": 0").replace("\"blue\": 1", "\"blue\": 0")); }
    @Test void acceptsOneDisabledColorWhenOtherColorsRemain() { assertThat(validator.parse(json.replace("\"red\": 1", "\"red\": 0"), 4).concentration().colorWeights().red()).isZero(); }
    @Test void rejectsNullNestedConfiguration() { assertInvalid(json.replaceFirst("\"physics\"\\s*:\\s*\\{[^}]+}", "\"physics\": null")); }
    @Test void rejectsFractionalDurationInsteadOfTruncatingIt() { assertInvalid(json.replace("\"segmentDuration\": 30", "\"segmentDuration\": 30.9")); }
    @Test void rejectsFractionalVersionInsteadOfTruncatingIt() { assertInvalid(json.replace("\"version\": 4", "\"version\": 4.9")); }
    @Test void rejectsFractionalTargetIndexInsteadOfTruncatingIt() { assertInvalid(json.replace("[3,2,4,1,5,0,6]", "[3.9,2,4,1,5,0,6]")); }
    @Test void rejectsStringInsteadOfInteger() { assertInvalid(json.replace("\"segmentDuration\": 30", "\"segmentDuration\": \"30\"")); }
    @Test void rejectsStringInsteadOfDouble() { assertInvalid(json.replace("\"gravity\": 9.81", "\"gravity\": \"9.81\"")); }
    @Test void rejectsStringInsteadOfTargetIndex() { assertInvalid(json.replace("[3,2,4,1,5,0,6]", "[\"3\",2,4,1,5,0,6]")); }
    @Test void rejectsBooleanInsteadOfNumber() { assertInvalid(json.replace("\"gravity\": 9.81", "\"gravity\": true")); }
    @Test void rejectsNullInsteadOfPrimitive() { assertInvalid(json.replace("\"ballFriction\": 0.22", "\"ballFriction\": null")); }
    @Test void rejectsTrailingJsonTokens() { assertInvalid(json + " {}"); }
    @Test void acceptsBallAtMaximumSegmentRelativeDiameter() { assertThat(validator.parse(json.replace("\"ballRadius\": 0.9", "\"ballRadius\": 1.1"), 4).physics().ballRadius()).isEqualTo(1.1); }
    @Test void rejectsInactiveLegacySchema() { assertInvalid(json.replace("\"schemaVersion\": 2", "\"schemaVersion\": 1")); }
    @Test void rejectsLegacyTorqueInsteadOfImpulse() { assertInvalid(json.replace("\"playerImpulse\": 0.65", "\"playerTorque\": 1.8")); }
    @Test void rejectsZeroImpulse() { assertInvalid(json.replace("\"playerImpulse\": 0.65", "\"playerImpulse\": 0")); }
    @Test void acceptsLegacyAngleWithoutRestitution() {
        var legacyJson = json.replace("\"version\": 4", "\"version\": 3")
                .replace("\"ballRestitution\": 0.45", "\"maxBoardAngle\": 0.32");
        var config = validator.parse(legacyJson, 3);
        assertThat(config.physics().maxBoardAngle()).isEqualTo(0.32);
        assertThat(config.physics().ballRestitution()).isNull();
    }
    @Test void acceptsBothOptionalPhysicsFieldsMissing() {
        var config = validator.parse(json.replace(", \"ballRestitution\": 0.45", ""), 4);
        assertThat(config.physics().maxBoardAngle()).isNull();
        assertThat(config.physics().ballRestitution()).isNull();
    }
    @Test void rejectsNegativeRestitution() { assertInvalid(json.replace("\"ballRestitution\": 0.45", "\"ballRestitution\": -0.01")); }
    @Test void rejectsRestitutionAboveOne() { assertInvalid(json.replace("\"ballRestitution\": 0.45", "\"ballRestitution\": 1.01")); }
    @Test void acceptsRestitutionBoundaries() {
        assertThat(validator.parse(json.replace("\"ballRestitution\": 0.45", "\"ballRestitution\": 0"), 4).physics().ballRestitution()).isZero();
        assertThat(validator.parse(json.replace("\"ballRestitution\": 0.45", "\"ballRestitution\": 1"), 4).physics().ballRestitution()).isEqualTo(1);
    }
    @Test void rejectsStringRestitution() { assertInvalid(json.replace("\"ballRestitution\": 0.45", "\"ballRestitution\": \"0.45\"")); }
    @Test void omitsMissingOptionalFieldsFromSerializedJson() throws Exception {
        var config = validator.parse(json.replace(", \"ballRestitution\": 0.45", ""), 4);
        assertThat(new ObjectMapper().writeValueAsString(config)).doesNotContain("\"maxBoardAngle\"", "\"ballRestitution\"");
    }
    @Test void rejectsMissingColorWeightDespiteOptionalPhysicsFields() { assertInvalid(json.replace("\"red\": 1,", "")); }
    @Test void keepsTheSharedMapperUnchanged() throws Exception {
        var sharedMapper = new ObjectMapper();
        var originalSetting = sharedMapper.isEnabled(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_FLOAT_AS_INT);
        new ConfigurationValidator(sharedMapper, factory.getValidator());
        assertThat(sharedMapper.isEnabled(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_FLOAT_AS_INT)).isEqualTo(originalSetting);
        assertThat(sharedMapper.readValue("\"12\"", Integer.class)).isEqualTo(12);
    }
    private void assertInvalid(String value) { assertThatThrownBy(() -> validator.parse(value, 4)).isInstanceOf(InvalidConfigurationException.class); }
}
