package com.flightline.catalogue;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
abstract class CatalogueDatabaseAssertions {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired Flyway flyway;
    @Test void migrationsAreAppliedAndRepeatableWithoutDuplicateSeeds() {
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(flyway.info().applied()).hasSize(8);
        assertThat(flyway.migrate().migrationsExecuted).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM stages", Integer.class)).isEqualTo(4);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM exercises", Integer.class)).isEqualTo(17);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM exercise_modes", Integer.class)).isEqualTo(21);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM exercise_configurations", Integer.class)).isEqualTo(20);
        assertThat(jdbc.queryForObject("SELECT JSON_VALUE(configuration_json, '$.schemaVersion') FROM exercise_configurations WHERE exercise_id=1 AND version=1", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT JSON_VALUE(configuration_json, '$.physics.playerImpulse') FROM exercise_configurations WHERE version=2", Double.class)).isEqualTo(0.32);
        assertThat(jdbc.queryForObject("SELECT JSON_VALUE(configuration_json, '$.physics.maxBoardAngle') FROM exercise_configurations WHERE version=3", Double.class)).isEqualTo(0.32);
    }
    @Test void realCatalogueEndpointsExposeSeedData() throws Exception {
        mvc.perform(get("/api/v1/stages")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(get("/api/v1/stages/2")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("available"));
        for (String guideStage : java.util.List.of("3", "4")) {
            mvc.perform(get("/api/v1/stages/" + guideStage)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("available"));
            mvc.perform(get("/api/v1/stages/" + guideStage + "/exercises")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        }
        mvc.perform(get("/api/v1/stages/1/exercises")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(13));
        mvc.perform(get("/api/v1/stages/1/exercises/hand-eye")).andExpect(status().isOk()).andExpect(jsonPath("$.exerciseType").value("hand-eye"));
        mvc.perform(get("/api/v1/stages/1/exercises/hand-eye/modes")).andExpect(status().isOk()).andExpect(jsonPath("$[4].slug").value("full-practice"));
    }
    @Test void configurationIsDirectTypedJsonWithFixedTiming() throws Exception {
        mvc.perform(get("/api/v1/stages/1/exercises/hand-eye/config")).andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaVersion").value(2)).andExpect(jsonPath("$.version").value(4))
                .andExpect(jsonPath("$.segmentDuration").value(30)).andExpect(jsonPath("$.segmentCount").value(7))
                .andExpect(jsonPath("$.targetSequence").value(org.hamcrest.Matchers.contains(3, 2, 4, 1, 5, 0, 6)))
                .andExpect(jsonPath("$.physics.fixedStepHz").value(120))
                .andExpect(jsonPath("$.physics.playerImpulse").value(0.65))
                .andExpect(jsonPath("$.physics.ballRadius").value(0.9))
                .andExpect(jsonPath("$.physics.ballRestitution").value(0.45))
                .andExpect(jsonPath("$.physics.maxBoardAngle").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.physics.playerTorque").doesNotExist());
    }
    @Test void allNewAssessmentsExposeValidatedConfigurationsAndStandardModes() throws Exception {
        var rows=jdbc.queryForList("SELECT slug FROM exercises WHERE exercise_type='assessment' ORDER BY display_order", String.class);
        assertThat(rows).hasSize(12);
        for(String slug:rows) {
            mvc.perform(get("/api/v1/stages/1/exercises/"+slug+"/config")).andExpect(status().isOk())
                .andExpect(jsonPath("$.exerciseType").value("assessment")).andExpect(jsonPath("$.contentId").value(slug))
                .andExpect(jsonPath("$.version").value(1));
            mvc.perform(get("/api/v1/stages/1/exercises/"+slug+"/modes")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("standard"));
        }
    }
    @Test void missingAndComingSoonResourcesReturn404() throws Exception {
        mvc.perform(get("/api/v1/stages/99")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/stages/2/exercises/hand-eye")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/stages/1/exercises/memory/config")).andExpect(status().isNotFound());
    }
    @Test void stageTwoContainsFourValidatedExercises() throws Exception {
        mvc.perform(get("/api/v1/stages/2/exercises")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
        for(String slug:java.util.List.of("personality","flight-multitasking","cognitive-foundation","motivation")) {
            mvc.perform(get("/api/v1/stages/2/exercises/"+slug+"/config")).andExpect(status().isOk()).andExpect(jsonPath("$.exerciseType").value("stage-two")).andExpect(jsonPath("$.contentId").value(slug));
            mvc.perform(get("/api/v1/stages/2/exercises/"+slug+"/modes")).andExpect(status().isOk()).andExpect(jsonPath("$[0].slug").value("standard"));
            mvc.perform(get("/api/v1/stages/1/exercises/"+slug+"/config")).andExpect(status().isNotFound());
        }
    }
    @Test @Transactional void databaseRejectsDuplicateConfigurationVersion() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO exercise_configurations (id, exercise_id, configuration_json, version) SELECT 99, exercise_id, configuration_json, version FROM exercise_configurations WHERE version=4"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test @Transactional void databaseRejectsOrphanConfiguration() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO exercise_configurations (id, exercise_id, configuration_json, version) VALUES (99, 999, '{}', 1)"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test @Transactional void databaseRejectsMalformedJson() {
        assertThatThrownBy(() -> jdbc.update("UPDATE exercise_configurations SET configuration_json='broken' WHERE id=1"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test @Transactional void corruptButValidJsonIsRejectedAtReadTime() throws Exception {
        jdbc.update("UPDATE exercise_configurations SET configuration_json=JSON_SET(configuration_json, '$.segmentDuration', 29) WHERE version=4");
        mvc.perform(get("/api/v1/stages/1/exercises/hand-eye/config")).andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value("INVALID_CONFIGURATION"));
    }
}
