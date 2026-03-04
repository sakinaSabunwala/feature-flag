package com.featureflag.feature_flag_service.dto;

import lombok.Data;

@Data
public class UpdateFeatureDTO {
    String description;
    Boolean defaultState;
}
