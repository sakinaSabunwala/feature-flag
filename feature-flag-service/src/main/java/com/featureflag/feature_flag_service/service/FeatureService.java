package com.featureflag.feature_flag_service.service;

import com.featureflag.feature_flag_service.dto.CreateFeatureDTO;
import com.featureflag.feature_flag_service.exception.DuplicateFeatureException;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeatureService{

    @Autowired
    FeatureRepository featureRepository;

    public Features createFeature(CreateFeatureDTO createFeatureDTO){
        featureRepository.findByFeatureKey(createFeatureDTO.getFeatureKey()).ifPresent(f -> {
           throw new DuplicateFeatureException("Feature already exist" + createFeatureDTO.getFeatureKey());
        });
        Features feature = new Features();
        feature.setFeatureKey(createFeatureDTO.getFeatureKey());
        feature.setDescription(createFeatureDTO.getDescription());
        feature.setDefaultState(createFeatureDTO.getDefaultState());
        return featureRepository.save(feature);
    }

    public List<Features> getAllFeatures(){
        return featureRepository.findAll();
    }
}
