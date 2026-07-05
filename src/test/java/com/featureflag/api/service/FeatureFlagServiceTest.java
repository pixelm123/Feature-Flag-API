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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeatureFlagServiceTest {

    @Mock
    private FeatureFlagRepository repository;

    private FeatureFlagService service;

    private final FeatureFlagMapper mapper = new FeatureFlagMapper();

    private FeatureFlag existingFlag;

    @BeforeEach
    void setUp() {
        service = new FeatureFlagService(repository, mapper);

        existingFlag = FeatureFlag.builder()
                .id(1L)
                .key("new-checkout")
                .description("Enable new checkout flow")
                .enabled(false)
                .environment(Environment.PROD)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createFlag_savesAndReturnsFlag() {
        CreateFeatureFlagRequest request = CreateFeatureFlagRequest.builder()
                .key("new-checkout")
                .description("Enable new checkout flow")
                .environment(Environment.PROD)
                .enabled(false)
                .build();

        when(repository.existsByKeyAndEnvironment("new-checkout", Environment.PROD)).thenReturn(false);
        when(repository.save(any(FeatureFlag.class))).thenReturn(existingFlag);

        FeatureFlagResponse response = service.createFlag(request);

        assertThat(response.getKey()).isEqualTo("new-checkout");
        assertThat(response.getEnvironment()).isEqualTo(Environment.PROD);
        verify(repository).save(any(FeatureFlag.class));
    }

    @Test
    void createFlag_duplicateKeyInSameEnvironment_throwsConflict() {
        CreateFeatureFlagRequest request = CreateFeatureFlagRequest.builder()
                .key("new-checkout")
                .environment(Environment.PROD)
                .enabled(false)
                .build();

        when(repository.existsByKeyAndEnvironment("new-checkout", Environment.PROD)).thenReturn(true);

        assertThatThrownBy(() -> service.createFlag(request))
                .isInstanceOf(DuplicateFeatureFlagException.class)
                .hasMessageContaining("already exists");

        verify(repository, never()).save(any());
    }

    @Test
    void getFlag_existingKey_returnsFlag() {
        when(repository.findFirstByKeyOrderByIdAsc("new-checkout")).thenReturn(Optional.of(existingFlag));

        FeatureFlagResponse response = service.getFlag("new-checkout", null);

        assertThat(response.getKey()).isEqualTo("new-checkout");
        assertThat(response.isEnabled()).isFalse();
    }

    @Test
    void getFlag_unknownKey_throwsNotFound() {
        when(repository.findFirstByKeyOrderByIdAsc("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getFlag("missing", null))
                .isInstanceOf(FeatureFlagNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void getFlag_withEnvironment_usesEnvironmentLookup() {
        when(repository.findByKeyAndEnvironment("new-checkout", Environment.PROD))
                .thenReturn(Optional.of(existingFlag));

        FeatureFlagResponse response = service.getFlag("new-checkout", Environment.PROD);

        assertThat(response.getEnvironment()).isEqualTo(Environment.PROD);
        verify(repository).findByKeyAndEnvironment("new-checkout", Environment.PROD);
    }

    @Test
    void getAll_returnsPagedResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeatureFlag> page = new PageImpl<>(List.of(existingFlag), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        Page<FeatureFlagResponse> result = service.getAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getKey()).isEqualTo("new-checkout");
    }

    @Test
    void updateFlag_togglesEnabled() {
        when(repository.findFirstByKeyOrderByIdAsc("new-checkout")).thenReturn(Optional.of(existingFlag));
        when(repository.save(any(FeatureFlag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateFeatureFlagRequest request = UpdateFeatureFlagRequest.builder().enabled(true).build();
        FeatureFlagResponse response = service.updateFlag("new-checkout", null, request);

        assertThat(response.isEnabled()).isTrue();
    }

    @Test
    void updateFlag_unknownKey_throwsNotFound() {
        when(repository.findFirstByKeyOrderByIdAsc("missing")).thenReturn(Optional.empty());

        UpdateFeatureFlagRequest request = UpdateFeatureFlagRequest.builder().enabled(true).build();

        assertThatThrownBy(() -> service.updateFlag("missing", null, request))
                .isInstanceOf(FeatureFlagNotFoundException.class);
    }

    @Test
    void deleteFlag_existingKey_deletesFlag() {
        when(repository.findFirstByKeyOrderByIdAsc("new-checkout")).thenReturn(Optional.of(existingFlag));

        service.deleteFlag("new-checkout", null);

        verify(repository).delete(existingFlag);
    }

    @Test
    void deleteFlag_unknownKey_throwsNotFound() {
        when(repository.findFirstByKeyOrderByIdAsc("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteFlag("missing", null))
                .isInstanceOf(FeatureFlagNotFoundException.class);

        verify(repository, never()).delete(any());
    }

    @Test
    void bulkToggle_togglesAllProvidedKeys() {
        FeatureFlag other = FeatureFlag.builder()
                .id(2L)
                .key("holiday-banner")
                .enabled(false)
                .environment(Environment.PROD)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(repository.findFirstByKeyOrderByIdAsc("new-checkout")).thenReturn(Optional.of(existingFlag));
        when(repository.findFirstByKeyOrderByIdAsc("holiday-banner")).thenReturn(Optional.of(other));
        when(repository.save(any(FeatureFlag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BulkToggleRequest request = BulkToggleRequest.builder()
                .keys(List.of("new-checkout", "holiday-banner"))
                .enabled(true)
                .build();

        List<FeatureFlagResponse> responses = service.bulkToggle(request);

        assertThat(responses).hasSize(2);
        assertThat(responses).allMatch(FeatureFlagResponse::isEnabled);
    }
}
