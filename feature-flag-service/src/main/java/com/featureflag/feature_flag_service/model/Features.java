package com.featureflag.feature_flag_service.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "features")
public class Features {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true,nullable = false)
    private String featureKey;

    @Column(nullable = false)
    private Boolean defaultState;

    private String description;
}
