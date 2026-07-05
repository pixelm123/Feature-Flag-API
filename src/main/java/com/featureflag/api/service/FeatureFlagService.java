package com.featureflag.api.service;

import com.featureflag.api.dto.BulkToggleRequest;
import com.featureflag.api.dto.CreateFeatureFlagRequest;
import com.featureflag.api.dto.FeatureFlagResponse;
import com.featureflag.api.dto.UpdateFeatureFlagRequest;
import com.featureflag.api.entity.Environment;
import com.featureflag.api.entity.FeatureFlag;
import com.featureflag.api.exception.DuplicateFeatureFlagException;
import com.featureflag.api.exception.FeatureFlagNotFoundException;
import com.featureflag.api.mapper.FeatureFlagMapper;
import com.featureflag.api.repository.FeatureFlagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    private final FeatureFlagRepository repository;
    private final FeatureFlagMapper mapper;

    @Transactional
    public FeatureFlagResponse createFlag(CreateFeatureFlagRequest request) {
        if (repository.existsByKeyAndEnvironment(request.getKey(), request.getEnvironment())) {
            throw new DuplicateFeatureFlagException(
                    "Feature flag with key '" + request.getKey() + "' already exists in environment '"
                            + request.getEnvironment() + "'"
            );
        }

        FeatureFlag flag = mapper.toEntity(request);
        FeatureFlag saved = repository.save(flag);
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FeatureFlagResponse getFlag(String key, Environment environment) {
        FeatureFlag flag = findFlagOrThrow(key, environment);
        return mapper.toResponse(flag);
    }

    @Transactional(readOnly = true)
    public Page<FeatureFlagResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional
    public FeatureFlagResponse updateFlag(String key, Environment environment, UpdateFeatureFlagRequest request) {
        FeatureFlag flag = findFlagOrThrow(key, environment);

        if (request.getEnabled() != null) {
            flag.setEnabled(request.getEnabled());
        }
        if (request.getDescription() != null) {
            flag.setDescription(request.getDescription());
        }

        FeatureFlag saved = repository.save(flag);
        return mapper.toResponse(saved);
    }

    @Transactional
    public void deleteFlag(String key, Environment environment) {
        FeatureFlag flag = findFlagOrThrow(key, environment);
        repository.delete(flag);
    }

    @Transactional
    public List<FeatureFlagResponse> bulkToggle(BulkToggleRequest request) {
        return request.getKeys().stream()
                .map(key -> {
                    FeatureFlag flag = findFlagOrThrow(key, null);
                    flag.setEnabled(request.isEnabled());
                    return mapper.toResponse(repository.save(flag));
                })
                .toList();
    }

    private FeatureFlag findFlagOrThrow(String key, Environment environment) {
        if (environment != null) {
            return repository.findByKeyAndEnvironment(key, environment)
                    .orElseThrow(() -> new FeatureFlagNotFoundException(
                            "Feature flag not found: '" + key + "' in environment '" + environment + "'"));
        }

        return repository.findFirstByKeyOrderByIdAsc(key)
                .orElseThrow(() -> new FeatureFlagNotFoundException("Feature flag not found: '" + key + "'"));
    }
}
