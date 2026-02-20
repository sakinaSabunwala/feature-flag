package com.featureflag.feature_flag_service.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "feature_availability")
public class FeatureAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "feature_key", nullable = false)
    private String featureKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "applies_to_type", nullable = false)
    private AppliesToType appliesToType;

    @Column(name = "applies_to_id", nullable = false)
    private String appliesToId;

    @Column(nullable = false)
    private boolean enabled;

}
