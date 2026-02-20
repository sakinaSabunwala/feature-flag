package com.featureflag.feature_flag_service.service;

import com.featureflag.feature_flag_service.dto.FeatureAvailabilityRequest;
import com.featureflag.feature_flag_service.exception.FeatureNotFoundException;
import com.featureflag.feature_flag_service.model.AppliesToType;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.repository.FeatureAvailabiltyRepository;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeatureAvailabilityServiceTest {

    private FeatureAvailabiltyRepository featureAvailabiltyRepository;
    private FeatureRepository featureRepository;
    private FeatureAvailabilityService featureAvailabilityService;

    @BeforeEach
    void setUp() {
        featureAvailabiltyRepository = Mockito.mock(FeatureAvailabiltyRepository.class);
        featureRepository = Mockito.mock(FeatureRepository.class);
        featureAvailabilityService = new FeatureAvailabilityService();
        featureAvailabilityService.featureAvailabiltyRepository = featureAvailabiltyRepository;
        featureAvailabilityService.featureRepository = featureRepository;
    }

    @Test
    void setFeatureAvailability_throwsFeatureNotFound_whenFeatureMissing() {
        when(featureRepository.findByFeatureKey("missing")).thenReturn(Optional.empty());

        FeatureAvailabilityRequest request = new FeatureAvailabilityRequest();
        request.setAppliesToType(AppliesToType.USER);
        request.setAppliesToId("u1");
        request.setEnabled(true);

        assertThrows(FeatureNotFoundException.class,
                () -> featureAvailabilityService.setFeatureAvailability("missing", request));

        verify(featureAvailabiltyRepository, never()).save(any());
    }

    @Test
    void setFeatureAvailability_updatesExistingAvailability() {
        Features feature = new Features();
        when(featureRepository.findByFeatureKey("feature-1"))
                .thenReturn(Optional.of(feature));

        FeatureAvailability existing = new FeatureAvailability();
        existing.setFeatureKey("feature-1");
        existing.setAppliesToType(AppliesToType.USER);
        existing.setAppliesToId("u-old");
        existing.setEnabled(false);

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("feature-1"), eq(AppliesToType.USER), eq("u1")))
                .thenReturn(Optional.of(existing));

        when(featureAvailabiltyRepository.save(any(FeatureAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FeatureAvailabilityRequest request = new FeatureAvailabilityRequest();
        request.setAppliesToType(AppliesToType.USER);
        request.setAppliesToId("u1");
        request.setEnabled(true);

        FeatureAvailability result =
                featureAvailabilityService.setFeatureAvailability("feature-1", request);

        assertSame(existing, result);
        assertEquals("feature-1", result.getFeatureKey());
        assertEquals(AppliesToType.USER, result.getAppliesToType());
        assertEquals("u1", result.getAppliesToId());
        assertTrue(result.isEnabled());
    }

    @Test
    void setFeatureAvailability_createsNewAvailabilityWhenMissing() {
        Features feature = new Features();
        when(featureRepository.findByFeatureKey("feature-2"))
                .thenReturn(Optional.of(feature));

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                any(), any(), any()))
                .thenReturn(Optional.empty());

        when(featureAvailabiltyRepository.save(any(FeatureAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FeatureAvailabilityRequest request = new FeatureAvailabilityRequest();
        request.setAppliesToType(AppliesToType.GROUP);
        request.setAppliesToId("g1");
        request.setEnabled(false);

        FeatureAvailability result =
                featureAvailabilityService.setFeatureAvailability("feature-2", request);

        ArgumentCaptor<FeatureAvailability> captor =
                ArgumentCaptor.forClass(FeatureAvailability.class);
        verify(featureAvailabiltyRepository).save(captor.capture());

        FeatureAvailability toSave = captor.getValue();
        assertEquals("feature-2", toSave.getFeatureKey());
        assertEquals(AppliesToType.GROUP, toSave.getAppliesToType());
        assertEquals("g1", toSave.getAppliesToId());
        assertFalse(toSave.isEnabled());

        assertEquals(toSave.getFeatureKey(), result.getFeatureKey());
    }
}

