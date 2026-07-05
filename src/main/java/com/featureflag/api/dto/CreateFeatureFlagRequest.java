package com.featureflag.api.dto;

import com.featureflag.api.entity.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateFeatureFlagRequest {

    @NotBlank(message = "Key cannot be blank")
    @Size(max = 50, message = "Key must not exceed 50 characters")
    @Pattern(
            regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
            message = "Key must be lowercase, contain no spaces, and use hyphens to separate words (e.g. 'new-checkout')"
    )
    private String key;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotNull(message = "Environment is required")
    private Environment environment;

    private boolean enabled;
}
