package com.storeforge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sf_build")
public class Build {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String projectName;
  public String packageName;

  @Column(length = 2000)
  public String requested;

  @Column(length = 2000)
  public String resolved;

  public java.time.Instant createdAt = java.time.Instant.now();
}
