package com.storeforge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sf_module")
public class Module {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String code;
  public String title;
  public String description;
}
