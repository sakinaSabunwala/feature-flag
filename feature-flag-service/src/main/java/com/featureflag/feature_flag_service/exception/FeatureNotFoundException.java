package com.featureflag.feature_flag_service.exception;

public class FeatureNotFoundException extends RuntimeException{
    public FeatureNotFoundException(String message){
        super(message);
    }
}
