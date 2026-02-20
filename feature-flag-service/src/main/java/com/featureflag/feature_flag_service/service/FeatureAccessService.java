package com.featureflag.feature_flag_service.service;
import com.featureflag.feature_flag_service.dto.FeatureAccessRequest;
import com.featureflag.feature_flag_service.exception.FeatureNotFoundException;
import com.featureflag.feature_flag_service.model.AppliesToType;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.repository.FeatureAvailabiltyRepository;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FeatureAccessService {

    @Autowired
    FeatureRepository featureRepository;

    @Autowired
    FeatureAvailabiltyRepository featureAvailabiltyRepository;


    public boolean hasAccess(FeatureAccessRequest request) {
        Features feature = featureRepository
                .findByFeatureKey(request.getFeatureKey())
                .orElseThrow(() ->
                        new FeatureNotFoundException(
                                "Feature not found: " + request.getFeatureKey()
                        )
                );
        if (request.getUserId() != null) {
            Optional<FeatureAvailability> userAccess = featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                    request.getFeatureKey(), AppliesToType.USER, request.getGroupId()
            );

            if (userAccess.isPresent()) {
                return userAccess.get().isEnabled();
            }
        }

        if (request.getGroupId() != null) {
            Optional<FeatureAvailability> groupAccess = featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                    request.getFeatureKey(), AppliesToType.GROUP, request.getGroupId()
            );

            if (groupAccess.isPresent()) {
                return groupAccess.get().isEnabled();
            }
        }

        if (request.getGroupId() != null && request.getUserId() != null && request.getUserId().isEmpty() && request.getGroupId().isEmpty()) {
            return feature.getDefaultState();
        }

        return false;
    }
    }
