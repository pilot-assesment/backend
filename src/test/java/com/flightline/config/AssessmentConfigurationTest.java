package com.flightline.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class AssessmentConfigurationTest {
    private final ConfigurationValidator validator = new ConfigurationValidator(new ObjectMapper(), Validation.buildDefaultValidatorFactory().getValidator());
    private final String json = """
        {"schemaVersion":1,"version":1,"exerciseType":"assessment","contentId":"visual-perception",
        "questionCount":30,"totalSeconds":900,"prepareSeconds":4,"exposureSeconds":5,"answerSeconds":0,"readingSeconds":0}
        """;
    @Test void parsesAssessmentWithoutChangingHandEyeContract() {
        assertThat(validator.parseAny(json,1)).isInstanceOf(AssessmentConfiguration.class);
        var config=(AssessmentConfiguration)validator.parseAny(json,1);
        assertThat(config.exposureSeconds()).isEqualTo(5);
        assertThat(config.questionCount()).isEqualTo(30);
    }
    @Test void rejectsChangedRulesMissingFieldsCoercionAndUnknownFields() {
        for(String invalid:new String[]{json.replace("\"exposureSeconds\":5","\"exposureSeconds\":6"),json.replace("\"prepareSeconds\":4,",""),json.replace("\"questionCount\":30","\"questionCount\":\"30\""),json.replace("\"questionCount\":30","\"questionCount\":30.1"),json.replace("\"readingSeconds\":0","\"readingSeconds\":0,\"extra\":1")})
            assertThatThrownBy(()->validator.parseAny(invalid,1)).isInstanceOf(InvalidConfigurationException.class);
    }
    @Test void rejectsVersionMismatchAndUnknownContent() {
        assertThatThrownBy(()->validator.parseAny(json,2)).isInstanceOf(InvalidConfigurationException.class);
        assertThatThrownBy(()->validator.parseAny(json.replace("visual-perception","unknown"),1)).isInstanceOf(InvalidConfigurationException.class);
    }
}
