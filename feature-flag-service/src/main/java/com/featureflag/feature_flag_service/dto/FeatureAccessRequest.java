package com.featureflag.feature_flag_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FeatureAccessRequest {

    @NotBlank
    private String featureKey;

    private String userId;
    private String groupId;
}
