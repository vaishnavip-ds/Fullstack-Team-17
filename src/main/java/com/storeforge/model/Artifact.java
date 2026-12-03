package com.storeforge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sf_artifact")
public class Artifact {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(unique = true)
  public Long buildId;

  @Lob public byte[] content;
  public String filename;
  public String sha256;
}
