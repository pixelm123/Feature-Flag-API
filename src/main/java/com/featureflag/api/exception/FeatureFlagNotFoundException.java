package com.featureflag.api.exception;

public class FeatureFlagNotFoundException extends RuntimeException {

    public FeatureFlagNotFoundException(String message) {
        super(message);
    }
}
