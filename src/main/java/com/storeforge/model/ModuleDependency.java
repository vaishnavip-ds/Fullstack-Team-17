package com.storeforge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sf_moduledependency")
public class ModuleDependency {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String moduleCode;
  public String prerequisite;
  public String reason;
}
