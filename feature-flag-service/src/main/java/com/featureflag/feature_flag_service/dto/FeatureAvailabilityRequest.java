package com.featureflag.feature_flag_service.dto;

import com.featureflag.feature_flag_service.model.AppliesToType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class FeatureAvailabilityRequest {

    @NotNull
    private AppliesToType appliesToType;

    @NotBlank
    private String appliesToId;

    @NotNull
    private Boolean enabled;
}
