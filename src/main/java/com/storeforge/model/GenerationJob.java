package com.storeforge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sf_generationjob")
public class GenerationJob {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public Long buildId;
  public String status;

  @Column(length = 1000)
  public String error;

  public java.time.Instant createdAt = java.time.Instant.now();
}
