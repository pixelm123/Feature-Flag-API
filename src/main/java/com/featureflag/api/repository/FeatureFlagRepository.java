package com.featureflag.api.repository;

import com.featureflag.api.entity.Environment;
import com.featureflag.api.entity.FeatureFlag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {

    Optional<FeatureFlag> findFirstByKeyOrderByIdAsc(String key);

    List<FeatureFlag> findByKey(String key);

    Optional<FeatureFlag> findByKeyAndEnvironment(String key, Environment environment);

    boolean existsByKeyAndEnvironment(String key, Environment environment);

    Page<FeatureFlag> findAll(Pageable pageable);

    void deleteByKey(String key);
}
