package com.featureflag.feature_flag_service.service;

import com.featureflag.feature_flag_service.dto.CreateFeatureDTO;
import com.featureflag.feature_flag_service.dto.UpdateFeatureDTO;
import com.featureflag.feature_flag_service.exception.DuplicateFeatureException;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.repository.FeatureAvailabiltyRepository;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Service
public class FeatureService{

    @Autowired
    FeatureRepository featureRepository;

    @Autowired
    FeatureAvailabiltyRepository featureAvailabiltyRepository;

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

    public Page<Features> getAllFeaturesByPageSize(int page , int size){
        Pageable pageable = PageRequest.of(page,size,Sort.by("featureKey"));
        return featureRepository.findAll(pageable);
    }


    public Features updateFeature(String featureKey ,UpdateFeatureDTO updateFeatureDTO) throws Exception {
        Features features = featureRepository.findByFeatureKey(featureKey).orElseThrow(() -> new Exception("Feature Not Found!!!"));

        features.setDescription(updateFeatureDTO.getDescription());
        features.setDefaultState(updateFeatureDTO.getDefaultState());

        return featureRepository.save(features);

    }

    @Transactional
    public void deleteFeature(String featureKey){
        Features feature = featureRepository.findByFeatureKey(featureKey).orElseThrow(() -> new RuntimeException("Feature not found.!!"));

        featureAvailabiltyRepository.deleteByFeatureKey(featureKey);
        featureRepository.delete(feature);

    }

    public List<Features> getAllFeatures(){
        return featureRepository.findAll();
    }
}
