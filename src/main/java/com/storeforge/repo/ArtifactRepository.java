package com.storeforge.repo;

import com.storeforge.model.Artifact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
  java.util.Optional<Artifact> findByBuildId(Long buildId);
}
