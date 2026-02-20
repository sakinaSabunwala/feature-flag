package com.featureflag.feature_flag_service.exception;

public class DuplicateFeatureException extends RuntimeException{
    public DuplicateFeatureException(String message){
        super(message);
    }
}
