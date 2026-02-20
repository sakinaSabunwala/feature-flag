package com.featureflag.feature_flag_service.repository;

import com.featureflag.feature_flag_service.model.Features;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeatureRepository extends JpaRepository<Features,Long> {

    Optional<Features> findByFeatureKey(String featureKey);
}
