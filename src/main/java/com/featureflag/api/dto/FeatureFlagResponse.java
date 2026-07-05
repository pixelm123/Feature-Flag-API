package com.featureflag.api.dto;

import com.featureflag.api.entity.Environment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlagResponse {

    private Long id;
    private String key;
    private String description;
    private boolean enabled;
    private Environment environment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
