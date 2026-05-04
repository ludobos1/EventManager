package com.ludobos1.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Registration {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @ManyToOne
  private User user;
  @ManyToOne
  private Event event;
}
