package com.featureflag.feature_flag_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.featureflag.feature_flag_service.dto.CreateFeatureDTO;
import com.featureflag.feature_flag_service.dto.FeatureAccessRequest;
import com.featureflag.feature_flag_service.dto.FeatureAvailabilityRequest;
import com.featureflag.feature_flag_service.dto.UpdateFeatureDTO;
import com.featureflag.feature_flag_service.model.AppliesToType;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.service.FeatureAccessService;
import com.featureflag.feature_flag_service.service.FeatureAvailabilityService;
import com.featureflag.feature_flag_service.service.FeatureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FeatureControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    private FeatureService featureService;

    private FeatureAvailabilityService featureAvailabilityService;

    private FeatureAccessService featureAccessService;

    @BeforeEach
    void setUp() {
        featureService = Mockito.mock(FeatureService.class);
        featureAvailabilityService = Mockito.mock(FeatureAvailabilityService.class);
        featureAccessService = Mockito.mock(FeatureAccessService.class);

        FeatureController controller = new FeatureController();
        controller.featureService = featureService;
        controller.featureAvailabilityService = featureAvailabilityService;
        controller.featureAccessService = featureAccessService;

        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void saveFeature_returnsSavedFeature() throws Exception {
        CreateFeatureDTO dto = new CreateFeatureDTO();
        dto.setFeatureKey("f1");
        dto.setDefaultState(true);
        dto.setDescription("desc");

        Features saved = new Features();
        saved.setId(1L);
        saved.setFeatureKey("f1");
        saved.setDefaultState(true);
        saved.setDescription("desc");

        when(featureService.createFeature(any(CreateFeatureDTO.class))).thenReturn(saved);

        mockMvc.perform(post("/api/feature/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.featureKey").value("f1"))
                .andExpect(jsonPath("$.defaultState").value(true))
                .andExpect(jsonPath("$.description").value("desc"));
    }

    @Test
    void getAllFeatures_paged_returnsPageOfFeatures() throws Exception {
        Features f1 = new Features();
        f1.setId(1L);
        f1.setFeatureKey("f1");
        f1.setDefaultState(true);

        Page<Features> page =
                new PageImpl<>(List.of(f1), PageRequest.of(0, 10), 1);

        when(featureService.getAllFeaturesByPageSize(0, 10))
                .thenReturn(page);

        mockMvc.perform(get("/api/feature/getAll")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].featureKey").value("f1"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void setAvailability_returnsSavedAvailability() throws Exception {
        FeatureAvailabilityRequest request = new FeatureAvailabilityRequest();
        request.setAppliesToType(AppliesToType.USER);
        request.setAppliesToId("u1");
        request.setEnabled(true);

        FeatureAvailability availability = new FeatureAvailability();
        availability.setFeatureKey("f1");
        availability.setAppliesToType(AppliesToType.USER);
        availability.setAppliesToId("u1");
        availability.setEnabled(true);

        when(featureAvailabilityService.setFeatureAvailability(eq("f1"), any(FeatureAvailabilityRequest.class)))
                .thenReturn(availability);

        mockMvc.perform(post("/api/feature/{featureKey}/availability", "f1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.featureKey").value("f1"))
                .andExpect(jsonPath("$.appliesToType").value("USER"))
                .andExpect(jsonPath("$.appliesToId").value("u1"))
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    void checkAccess_returnsEnabledFlag() throws Exception {
        FeatureAccessRequest request = new FeatureAccessRequest();
        request.setFeatureKey("f1");
        request.setUserId("u1");
        request.setGroupId("g1");

        when(featureAccessService.hasAccess(any(FeatureAccessRequest.class))).thenReturn(true);

        mockMvc.perform(post("/api/feature/check-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    void getUsers_returnsStaticUsers() throws Exception {
        mockMvc.perform(get("/api/feature/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value("u1"))
                .andExpect(jsonPath("$[1].id").value("u2"))
                .andExpect(jsonPath("$[2].id").value("u3"));
    }

    @Test
    void getGroups_returnsStaticGroups() throws Exception {
        mockMvc.perform(get("/api/feature/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value("g1"))
                .andExpect(jsonPath("$[1].id").value("g2"))
                .andExpect(jsonPath("$[2].id").value("g3"));
    }

    @Test
    void getAllFeatures_list_returnsListOfFeatures() throws Exception {
        Features f1 = new Features();
        f1.setId(1L);
        f1.setFeatureKey("f1");
        f1.setDefaultState(true);

        Features f2 = new Features();
        f2.setId(2L);
        f2.setFeatureKey("f2");
        f2.setDefaultState(false);

        when(featureService.getAllFeatures()).thenReturn(List.of(f1, f2));

        mockMvc.perform(get("/api/feature/getAllFeatures"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].featureKey").value("f1"))
                .andExpect(jsonPath("$[1].featureKey").value("f2"));
    }

    @Test
    void updateFeature_returnsUpdatedFeature() throws Exception {
        UpdateFeatureDTO dto = new UpdateFeatureDTO();
        dto.setDescription("new desc");
        dto.setDefaultState(false);

        Features updated = new Features();
        updated.setId(1L);
        updated.setFeatureKey("f1");
        updated.setDefaultState(false);
        updated.setDescription("new desc");

        when(featureService.updateFeature(eq("f1"), any(UpdateFeatureDTO.class)))
                .thenReturn(updated);

        mockMvc.perform(post("/api/feature/update/{featureKey}", "f1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.featureKey").value("f1"))
                .andExpect(jsonPath("$.defaultState").value(false))
                .andExpect(jsonPath("$.description").value("new desc"));
    }

    @Test
    void deleteFeature_returnsConfirmationMessage() throws Exception {
        mockMvc.perform(delete("/api/feature/delete/{featureKey}", "f1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Feature Deleted.."));
    }
}
