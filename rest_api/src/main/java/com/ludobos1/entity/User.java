package com.ludobos1.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String username;
  private String password;
  @ElementCollection(fetch = FetchType.EAGER)
  private List<String> roles = new ArrayList<>();
}
