package com.featureflag.feature_flag_service.service;

import com.featureflag.feature_flag_service.dto.FeatureAvailabilityRequest;
import com.featureflag.feature_flag_service.exception.DuplicateFeatureException;
import com.featureflag.feature_flag_service.exception.FeatureNotFoundException;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import com.featureflag.feature_flag_service.repository.FeatureAvailabiltyRepository;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeatureAvailabilityService {

    @Autowired
    FeatureAvailabiltyRepository featureAvailabiltyRepository;

    @Autowired
    FeatureRepository featureRepository;

    public FeatureAvailability setFeatureAvailability(String featureKey , FeatureAvailabilityRequest featureAvailabilityRequest){
        featureRepository.findByFeatureKey(featureKey).orElseThrow(()->
                new FeatureNotFoundException("Feature not found"));

        FeatureAvailability availability = featureAvailabiltyRepository.findByFeatureKeyAndAppliesToTypeAndAppliesToId(
                featureKey,featureAvailabilityRequest.getAppliesToType(),featureAvailabilityRequest.getAppliesToId()
        ).orElse(new FeatureAvailability());

        availability.setFeatureKey(featureKey);
        availability.setAppliesToId(featureAvailabilityRequest.getAppliesToId());
        availability.setAppliesToType(featureAvailabilityRequest.getAppliesToType());
        availability.setEnabled(featureAvailabilityRequest.getEnabled());

        return featureAvailabiltyRepository.save(availability);
    }
}
