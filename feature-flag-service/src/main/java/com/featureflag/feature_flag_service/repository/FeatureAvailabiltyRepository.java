package com.featureflag.feature_flag_service.repository;

import com.featureflag.feature_flag_service.model.AppliesToType;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeatureAvailabiltyRepository extends JpaRepository<FeatureAvailability,Long> {
    Optional<FeatureAvailability> findByFeatureKeyAndAppliesToTypeAndAppliesToId(
            String featureKey,
            AppliesToType appliesToType,
            String appliesToId
    );

    void deleteByFeatureKey(String featureKey);
}
