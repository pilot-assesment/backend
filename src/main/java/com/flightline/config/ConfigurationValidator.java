package com.flightline.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ConfigurationValidator {
    private static final List<Integer> TARGETS = List.of(3, 2, 4, 1, 5, 0, 6);
    private final ObjectReader reader;
    private final ObjectReader assessmentReader;
    private final ObjectMapper strictMapper;
    private final Validator validator;

    public ConfigurationValidator(ObjectMapper mapper, Validator validator) {
        // Catalogue JSON is a typed configuration contract. Do not mutate the
        // shared HTTP mapper or repair incorrect stored values by coercing them.
        this.strictMapper = mapper.copy();
        for (var type : List.of(LogicalType.Integer, LogicalType.Float)) {
            strictMapper.coercionConfigFor(type)
                    .setCoercion(CoercionInputShape.String, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.EmptyString, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail);
        }
        strictMapper.coercionConfigFor(LogicalType.Integer)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail);
        this.reader = strictMapper.readerFor(HandEyeConfiguration.class)
                .without(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .with(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                // Required record components explicitly carry @JsonProperty(required=true).
                // Only the two compatibility fields can be absent.
                .without(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        this.validator = validator;
        this.assessmentReader = reader.forType(AssessmentConfiguration.class);
    }

    public Object parseAny(String json, int recordVersion) {
        try {
            var tree = strictMapper.readTree(json);
            if (tree != null && "stage-two".equals(tree.path("exerciseType").asText())) {
                StageTwoConfiguration configuration = reader.forType(StageTwoConfiguration.class).readValue(json);
                configuration.validate(recordVersion);
                return configuration;
            }
            if (tree != null && tree.has("exerciseType")) {
                AssessmentConfiguration configuration = assessmentReader.readValue(json);
                configuration.validate(recordVersion);
                return configuration;
            }
            return parse(json, recordVersion);
        } catch (JsonProcessingException exception) {
            throw new InvalidConfigurationException("Configuration must match the supported schema.", exception);
        }
    }

    public HandEyeConfiguration parse(String json, int recordVersion) {
        try {
            return validate(reader.readValue(json), recordVersion);
        } catch (JsonProcessingException exception) {
            throw new InvalidConfigurationException("Configuration must match the supported schema.", exception);
        }
    }

    public HandEyeConfiguration validate(HandEyeConfiguration config, int recordVersion) {
        if (config == null || !validator.validate(config).isEmpty()) {
            throw new InvalidConfigurationException("Configuration contains missing or out-of-range values.");
        }
        if (!TARGETS.equals(config.targetSequence()) || config.version() != recordVersion) {
            throw new InvalidConfigurationException("Configuration sequence or version does not match its contract.");
        }
        var physics = config.physics();
        if (physics.ballRadius() * 2 > physics.boardLength() / 7 * 1.1 || physics.dropHeight() <= physics.ballRadius()) {
            throw new InvalidConfigurationException("Ball size and drop height must fit the board.");
        }
        var slow = config.concentration().slow();
        var fast = config.concentration().fast();
        var weights = config.concentration().colorWeights();
        if (weights.red() + weights.green() + weights.blue() <= 0) {
            throw new InvalidConfigurationException("At least one stimulus color must have a positive weight.");
        }
        if (slow.intervalMin() > slow.intervalMax() || fast.intervalMin() > fast.intervalMax()
                || slow.intervalMin() < fast.intervalMin() || slow.intervalMax() < fast.intervalMax()
                || slow.visibleFor() < fast.visibleFor() || slow.responseLimit() < fast.responseLimit()
                || slow.visibleFor() != slow.responseLimit() || fast.visibleFor() != fast.responseLimit()) {
            throw new InvalidConfigurationException("Stimulus difficulty endpoints must be ordered and visibility must cover the response window.");
        }
        return config;
    }
}
