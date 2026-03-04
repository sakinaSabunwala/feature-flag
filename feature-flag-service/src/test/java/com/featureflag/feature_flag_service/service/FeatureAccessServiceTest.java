package com.featureflag.feature_flag_service.service;

import com.featureflag.feature_flag_service.dto.FeatureAccessRequest;
import com.featureflag.feature_flag_service.exception.FeatureNotFoundException;
import com.featureflag.feature_flag_service.model.AppliesToType;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.repository.FeatureAvailabiltyRepository;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FeatureAccessServiceTest {

    private FeatureRepository featureRepository;
    private FeatureAvailabiltyRepository featureAvailabiltyRepository;
    private FeatureAccessService featureAccessService;

    @BeforeEach
    void setUp() {
        featureRepository = Mockito.mock(FeatureRepository.class);
        featureAvailabiltyRepository = Mockito.mock(FeatureAvailabiltyRepository.class);
        featureAccessService = new FeatureAccessService();
        featureAccessService.featureRepository = featureRepository;
        featureAccessService.featureAvailabiltyRepository = featureAvailabiltyRepository;
    }

    private FeatureAccessRequest buildRequest(String featureKey, String userId, String groupId) {
        FeatureAccessRequest request = new FeatureAccessRequest();
        request.setFeatureKey(featureKey);
        request.setUserId(userId);
        request.setGroupId(groupId);
        return request;
    }

    @Test
    void hasAccess_throwsFeatureNotFound_whenFeatureMissing() {
        FeatureAccessRequest request = buildRequest("missing", "u1", "g1");

        when(featureRepository.findByFeatureKey("missing")).thenReturn(Optional.empty());

        assertThrows(FeatureNotFoundException.class,
                () -> featureAccessService.hasAccess(request));
    }

    @Test
    void hasAccess_returnsUserAvailability_whenPresent() {
        Features feature = new Features();
        feature.setFeatureKey("f1");
        feature.setDefaultState(false);
        when(featureRepository.findByFeatureKey("f1"))
                .thenReturn(Optional.of(feature));

        FeatureAvailability userAvailability = new FeatureAvailability();
        userAvailability.setFeatureKey("f1");
        userAvailability.setAppliesToType(AppliesToType.USER);
        userAvailability.setAppliesToId("u1");
        userAvailability.setEnabled(true);

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f1"), eq(AppliesToType.USER), eq("u1")))
                .thenReturn(Optional.of(userAvailability));

        FeatureAccessRequest request = buildRequest("f1", "u1", "g1");

        boolean result = featureAccessService.hasAccess(request);

        assertTrue(result);
    }

    @Test
    void hasAccess_returnsGroupAvailability_whenUserAccessNotPresentButGroupIs() {
        Features feature = new Features();
        feature.setFeatureKey("f2");
        feature.setDefaultState(false);
        when(featureRepository.findByFeatureKey("f2"))
                .thenReturn(Optional.of(feature));

        // no user availability
        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f2"), eq(AppliesToType.USER), any()))
                .thenReturn(Optional.empty());

        FeatureAvailability groupAvailability = new FeatureAvailability();
        groupAvailability.setFeatureKey("f2");
        groupAvailability.setAppliesToType(AppliesToType.GROUP);
        groupAvailability.setAppliesToId("g1");
        groupAvailability.setEnabled(true);

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f2"), eq(AppliesToType.GROUP), eq("g1")))
                .thenReturn(Optional.of(groupAvailability));

        FeatureAccessRequest request = buildRequest("f2", "u1", "g1");

        boolean result = featureAccessService.hasAccess(request);

        assertTrue(result);
    }

    @Test
    void hasAccess_returnsDefaultState_whenBothIdsEmptyStrings() {
        Features feature = new Features();
        feature.setFeatureKey("f3");
        feature.setDefaultState(true);
        when(featureRepository.findByFeatureKey("f3"))
                .thenReturn(Optional.of(feature));

        FeatureAccessRequest request = buildRequest("f3", "", "");

        boolean result = featureAccessService.hasAccess(request);

        assertTrue(result);
        verify(featureAvailabiltyRepository, never())
                .findByFeatureKeyAndAppliesToTypeAndAppliesToId(any(), any(), any());
    }

    @Test
    void hasAccess_returnsDefaultState_whenNoAvailabilityAndIdsNotEmpty() {
        Features feature = new Features();
        feature.setFeatureKey("f4");
        feature.setDefaultState(true);
        when(featureRepository.findByFeatureKey("f4"))
                .thenReturn(Optional.of(feature));

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f4"), any(), any()))
                .thenReturn(Optional.empty());

        FeatureAccessRequest request = buildRequest("f4", "u1", "g1");

        boolean result = featureAccessService.hasAccess(request);

        assertTrue(result);
    }

    @Test
    void hasAccess_userAvailabilityTakesPrecedenceOverGroupAvailability() {
        Features feature = new Features();
        feature.setFeatureKey("f5");
        feature.setDefaultState(true);
        when(featureRepository.findByFeatureKey("f5"))
                .thenReturn(Optional.of(feature));

        FeatureAvailability userAvailability = new FeatureAvailability();
        userAvailability.setFeatureKey("f5");
        userAvailability.setAppliesToType(AppliesToType.USER);
        userAvailability.setAppliesToId("u1");
        userAvailability.setEnabled(false);

        FeatureAvailability groupAvailability = new FeatureAvailability();
        groupAvailability.setFeatureKey("f5");
        groupAvailability.setAppliesToType(AppliesToType.GROUP);
        groupAvailability.setAppliesToId("g1");
        groupAvailability.setEnabled(true);

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f5"), eq(AppliesToType.USER), eq("u1")))
                .thenReturn(Optional.of(userAvailability));

        // Even if group has an entry, user should win
        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f5"), eq(AppliesToType.GROUP), eq("g1")))
                .thenReturn(Optional.of(groupAvailability));

        FeatureAccessRequest request = buildRequest("f5", "u1", "g1");

        boolean result = featureAccessService.hasAccess(request);

        assertFalse(result);
    }

    @Test
    void hasAccess_usesGroupAvailability_whenUserIdIsBlank() {
        Features feature = new Features();
        feature.setFeatureKey("f6");
        feature.setDefaultState(false);
        when(featureRepository.findByFeatureKey("f6"))
                .thenReturn(Optional.of(feature));

        FeatureAvailability groupAvailability = new FeatureAvailability();
        groupAvailability.setFeatureKey("f6");
        groupAvailability.setAppliesToType(AppliesToType.GROUP);
        groupAvailability.setAppliesToId("g1");
        groupAvailability.setEnabled(true);

        when(featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                eq("f6"), eq(AppliesToType.GROUP), eq("g1")))
                .thenReturn(Optional.of(groupAvailability));

        FeatureAccessRequest request = buildRequest("f6", "   ", "g1");

        boolean result = featureAccessService.hasAccess(request);

        assertTrue(result);
        verify(featureAvailabiltyRepository, never())
                .findByFeatureKeyAndAppliesToTypeAndAppliesToId(eq("f6"), eq(AppliesToType.USER), any());
    }

    @Test
    void hasAccess_returnsDefaultState_whenIdsAreNull() {
        Features feature = new Features();
        feature.setFeatureKey("f7");
        feature.setDefaultState(true);
        when(featureRepository.findByFeatureKey("f7"))
                .thenReturn(Optional.of(feature));

        FeatureAccessRequest request = buildRequest("f7", null, null);

        boolean result = featureAccessService.hasAccess(request);

        assertTrue(result);
        verify(featureAvailabiltyRepository, never())
                .findByFeatureKeyAndAppliesToTypeAndAppliesToId(any(), any(), any());
    }
}

