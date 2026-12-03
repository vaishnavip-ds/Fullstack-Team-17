package @@PACKAGE@@;

import jakarta.persistence.*;

@Entity
public class Account {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(unique = true, nullable = false)
  public String username;

  public String password;
  public String role;

  protected Account() {}

  public Account(String u, String p, String r) {
    username = u;
    password = p;
    role = r;
  }
}
