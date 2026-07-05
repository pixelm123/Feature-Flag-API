package com.featureflag.api.controller;

import com.featureflag.api.dto.BulkToggleRequest;
import com.featureflag.api.dto.CreateFeatureFlagRequest;
import com.featureflag.api.dto.FeatureFlagResponse;
import com.featureflag.api.dto.UpdateFeatureFlagRequest;
import com.featureflag.api.entity.Environment;
import com.featureflag.api.service.FeatureFlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flags")
@RequiredArgsConstructor
@Tag(name = "Feature Flags", description = "Manage feature flags across environments")
public class FeatureFlagController {

    private final FeatureFlagService service;

    @PostMapping
    @Operation(summary = "Create a new feature flag")
    public ResponseEntity<FeatureFlagResponse> createFlag(@Valid @RequestBody CreateFeatureFlagRequest request) {
        FeatureFlagResponse response = service.createFlag(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{key}")
    @Operation(summary = "Get a feature flag by key")
    public ResponseEntity<FeatureFlagResponse> getFlag(
            @PathVariable String key,
            @RequestParam(required = false) Environment environment) {
        return ResponseEntity.ok(service.getFlag(key, environment));
    }

    @GetMapping
    @Operation(summary = "Get all feature flags (paginated)")
    public ResponseEntity<Page<FeatureFlagResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @PatchMapping("/{key}")
    @Operation(summary = "Update (partially) a feature flag, e.g. toggle enabled")
    public ResponseEntity<FeatureFlagResponse> updateFlag(
            @PathVariable String key,
            @RequestParam(required = false) Environment environment,
            @Valid @RequestBody UpdateFeatureFlagRequest request) {
        return ResponseEntity.ok(service.updateFlag(key, environment, request));
    }

    @PatchMapping("/bulk")
    @Operation(summary = "Toggle multiple feature flags at once")
    public ResponseEntity<List<FeatureFlagResponse>> bulkToggle(@Valid @RequestBody BulkToggleRequest request) {
        return ResponseEntity.ok(service.bulkToggle(request));
    }

    @DeleteMapping("/{key}")
    @Operation(summary = "Delete a feature flag")
    public ResponseEntity<Void> deleteFlag(
            @PathVariable String key,
            @RequestParam(required = false) Environment environment) {
        service.deleteFlag(key, environment);
        return ResponseEntity.noContent().build();
    }
}
