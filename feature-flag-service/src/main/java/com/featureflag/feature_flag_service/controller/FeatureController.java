package com.featureflag.feature_flag_service.controller;

import com.featureflag.feature_flag_service.dto.*;
import com.featureflag.feature_flag_service.model.FeatureAvailability;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.service.FeatureAccessService;
import com.featureflag.feature_flag_service.service.FeatureAvailabilityService;
import com.featureflag.feature_flag_service.service.FeatureService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200") // <-- allow Angular app
@RestController
@RequestMapping("/api/feature")
public class FeatureController {

    @Autowired
    FeatureService featureService;

    @Autowired
    FeatureAvailabilityService featureAvailabilityService;

    @Autowired
    FeatureAccessService featureAccessService;

    @PostMapping("/save")
    public Features saveFeature(@Valid @RequestBody CreateFeatureDTO createFeatureDTO){
        return featureService.createFeature(createFeatureDTO);
    }

    @GetMapping("/getAll")
    public Page<Features> getAllFeaturesByPageSize(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size){
        return featureService.getAllFeaturesByPageSize(page,size);
    }

    @PostMapping("/{featureKey}/availability")
    public FeatureAvailability setAvailability(
            @PathVariable String featureKey,
            @Valid @RequestBody FeatureAvailabilityRequest request) {

        return featureAvailabilityService.setFeatureAvailability(featureKey, request);
    }

    @PostMapping("/check-access")
    public Map<String, Boolean> checkAccess(
            @Valid @RequestBody FeatureAccessRequest request) {

        boolean enabled = featureAccessService.hasAccess(request);
        return Map.of("enabled", enabled);
    }

    @GetMapping("/users")
    public List<UserDto> getUsers() {
        return List.of(
                new UserDto("u1", "Alice"),
                new UserDto("u2", "Bob"),
                new UserDto("u3", "Charlie")
        );
    }

    @GetMapping("/groups")
    public List<GroupDto> getGroups() {
        return List.of(
                new GroupDto("g1", "Admin"),
                new GroupDto("g2", "Beta"),
                new GroupDto("g3", "Free")
        );
    }

    @PostMapping("update/{featureKey}")
    public Features updateFeature(@PathVariable String featureKey,@RequestBody UpdateFeatureDTO updateFeatureDTO) throws Exception {
        return featureService.updateFeature(featureKey,updateFeatureDTO);
    }

    @DeleteMapping("/delete/{featureKey}")
    public Map<String,String> deleteFeature(@PathVariable String featureKey){
        Map<String,String> response = new HashMap<>();
        featureService.deleteFeature(featureKey);
        response.put("message","Feature Deleted..");
        return response;
    }

    @GetMapping("/getAllFeatures")
    public List<Features> getAllFeatures(){
        return featureService.getAllFeatures();
    }
}
