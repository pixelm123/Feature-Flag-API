package com.featureflag.api.exception;

public class DuplicateFeatureFlagException extends RuntimeException {

    public DuplicateFeatureFlagException(String message) {
        super(message);
    }
}
