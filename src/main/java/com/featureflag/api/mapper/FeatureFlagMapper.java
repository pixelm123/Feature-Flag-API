package com.featureflag.api.mapper;

import com.featureflag.api.dto.CreateFeatureFlagRequest;
import com.featureflag.api.dto.FeatureFlagResponse;
import com.featureflag.api.entity.FeatureFlag;
import org.springframework.stereotype.Component;

@Component
public class FeatureFlagMapper {

    public FeatureFlag toEntity(CreateFeatureFlagRequest request) {
        return FeatureFlag.builder()
                .key(request.getKey())
                .description(request.getDescription())
                .environment(request.getEnvironment())
                .enabled(request.isEnabled())
                .build();
    }

    public FeatureFlagResponse toResponse(FeatureFlag flag) {
        return FeatureFlagResponse.builder()
                .id(flag.getId())
                .key(flag.getKey())
                .description(flag.getDescription())
                .enabled(flag.isEnabled())
                .environment(flag.getEnvironment())
                .createdAt(flag.getCreatedAt())
                .updatedAt(flag.getUpdatedAt())
                .build();
    }
}
