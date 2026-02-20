package com.featureflag.feature_flag_service.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateFeatureDTO {

    @NotBlank
    private String featureKey;

    @NotNull
    private Boolean defaultState;

    private String description;
}
