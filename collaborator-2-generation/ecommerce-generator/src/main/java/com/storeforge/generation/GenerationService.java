package com.storeforge.generation;

import com.storeforge.core.BuildService;
import com.storeforge.model.*;
import com.storeforge.repo.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GenerationService {
  private final BuildService builds;
  private final GenerationJobRepository jobs;
  private final ArtifactRepository artifacts;
  private final ProjectRenderer renderer;

  public GenerationService(
      BuildService b, GenerationJobRepository j, ArtifactRepository a, ProjectRenderer r) {
    builds = b;
    jobs = j;
    artifacts = a;
    renderer = r;
  }

  // A synchronous job is intentional for these small source archives. A unique artifact per
  // build plus serialization prevents duplicate generation races in this local single-node app.
  public synchronized GenerationJob generate(Long id) {
    var build = builds.get(id);
    var job = new GenerationJob();
    job.buildId = id;
    job.status = "RUNNING";
    jobs.save(job);
    try {
      byte[] bytes = renderer.render(build);
      var artifact = artifacts.findByBuildId(id).orElseGet(Artifact::new);
      artifact.buildId = id;
      artifact.content = bytes;
      artifact.filename = build.projectName + ".zip";
      artifact.sha256 =
          HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
      artifacts.save(artifact);
      job.status = "SUCCEEDED";
    } catch (Exception e) {
      job.status = "FAILED";
      job.error = "Project rendering failed. Check server logs.";
      org.slf4j.LoggerFactory.getLogger(getClass()).error("Generation failed for build " + id, e);
    }
    return jobs.save(job);
  }

  @Transactional(readOnly = true)
  public Artifact artifact(Long id) {
    builds.get(id);
    return artifacts
        .findByBuildId(id)
        .orElseThrow(
            () ->
                new ResponseStatusException(
                    HttpStatus.CONFLICT, "Generate the project before downloading."));
  }
}
