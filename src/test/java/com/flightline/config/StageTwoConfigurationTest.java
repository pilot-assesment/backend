package com.flightline.config;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class StageTwoConfigurationTest {
    private final ConfigurationValidator validator=new ConfigurationValidator(new ObjectMapper(),Validation.buildDefaultValidatorFactory().getValidator());
    private final String json="""
        {"schemaVersion":1,"version":1,"exerciseType":"stage-two","contentId":"cognitive-foundation","questionCount":36,"totalSeconds":1800}
        """;
    @Test void parsesAllStageTwoContracts(){
        for(var row:new Object[][]{{"personality",326,0},{"flight-multitasking",20,180},{"cognitive-foundation",36,1800},{"motivation",36,0}}){
            String value=json.replace("cognitive-foundation",(String)row[0]).replace("\"questionCount\":36","\"questionCount\":"+row[1]).replace("\"totalSeconds\":1800","\"totalSeconds\":"+row[2]);
            assertThat(validator.parseAny(value,1)).isInstanceOf(StageTwoConfiguration.class);
        }
    }
    @Test void rejectsIncorrectCountsTimingMissingFieldsAndCoercion(){
        for(String invalid:new String[]{json.replace("1800","1801"),json.replace("36","35"),json.replace("\"version\":1,",""),json.replace("\"version\":1","\"version\":\"1\""),json.replace("\"version\":1","\"version\":1.2"),json.replace("\"version\":1","\"version\":null"),json.replace("1800}","1800,\"unknown\":true}"),json.replace("cognitive-foundation","unknown")})
            assertThatThrownBy(()->validator.parseAny(invalid,1)).isInstanceOf(InvalidConfigurationException.class);
        assertThatThrownBy(()->validator.parseAny(json,2)).isInstanceOf(InvalidConfigurationException.class);
    }
}
