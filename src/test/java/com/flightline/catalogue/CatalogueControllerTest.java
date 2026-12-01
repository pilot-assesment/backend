package com.flightline.catalogue;

import com.flightline.catalogue.dto.*;
import com.flightline.config.InvalidConfigurationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogueController.class)
class CatalogueControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean CatalogueService service;
    @Test void listsStagesAsDtos() throws Exception {
        when(service.stages()).thenReturn(List.of(new StageDto("1", "Stage 1", "Foundations", 1, "available")));
        mvc.perform(get("/api/v1/stages")).andExpect(status().isOk()).andExpect(jsonPath("$[0].slug").value("1"))
                .andExpect(jsonPath("$[0].status").value("available")).andExpect(jsonPath("$[0].id").doesNotExist());
    }
    @Test void listsScopedExercises() throws Exception {
        when(service.exercises("1")).thenReturn(List.of(new ExerciseDto("hand-eye", "Hand-Eye Coordination", "Balance", "hand-eye", 1, "available")));
        mvc.perform(get("/api/v1/stages/1/exercises")).andExpect(status().isOk()).andExpect(jsonPath("$[0].exerciseType").value("hand-eye"));
    }
    @Test void listsModes() throws Exception {
        when(service.modes("1", "hand-eye")).thenReturn(List.of(new ModeDto("normal", "Normal", "Balance", "normal", 1, "available")));
        mvc.perform(get("/api/v1/stages/1/exercises/hand-eye/modes")).andExpect(status().isOk()).andExpect(jsonPath("$[0].slug").value("normal"));
    }
    @Test void missingStageHasConsistentError() throws Exception {
        when(service.stage("99")).thenThrow(new NotFoundException("Stage not found."));
        mvc.perform(get("/api/v1/stages/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/v1/stages/99")).andExpect(jsonPath("$.timestamp").exists());
    }
    @Test void malformedSlugIsRejectedBeforeService() throws Exception {
        mvc.perform(get("/api/v1/stages/INVALID!")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_IDENTIFIER"));
        verifyNoInteractions(service);
    }
    @Test void doesNotExposeConfigurationErrors() throws Exception {
        when(service.configuration("1", "hand-eye")).thenThrow(new InvalidConfigurationException("database-private-detail"));
        mvc.perform(get("/api/v1/stages/1/exercises/hand-eye/config")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INVALID_CONFIGURATION"))
                .andExpect(jsonPath("$.message").value("The exercise configuration is unavailable. Please try again later."));
    }
    @Test void rejectsWrites() throws Exception { mvc.perform(post("/api/v1/stages")).andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED")); }
    @Test void unsupportedMethodReportsSupportedMethods() throws Exception {
        mvc.perform(put("/api/v1/stages/1")).andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", org.hamcrest.Matchers.containsString("GET")))
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }
    @Test void unknownRouteReturnsJson404() throws Exception { mvc.perform(get("/api/v1/missing")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND")); }
    @Test void onlyPermittedOriginsReceiveCorsHeader() throws Exception {
        when(service.stages()).thenReturn(List.of());
        mvc.perform(get("/api/v1/stages").header("Origin", "http://localhost:5173")).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(get("/api/v1/stages").header("Origin", "https://untrusted.example")).andExpect(status().isForbidden());
    }
}
