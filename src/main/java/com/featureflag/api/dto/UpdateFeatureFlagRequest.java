package com.featureflag.api.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateFeatureFlagRequest {

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    private Boolean enabled;
}
