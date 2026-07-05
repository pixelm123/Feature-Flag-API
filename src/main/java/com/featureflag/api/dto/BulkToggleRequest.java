package com.featureflag.api.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkToggleRequest {

    @NotEmpty(message = "Keys list cannot be empty")
    private List<String> keys;

    private boolean enabled;
}
