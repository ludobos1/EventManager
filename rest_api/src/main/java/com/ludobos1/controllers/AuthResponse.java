package com.ludobos1.controllers;

import lombok.Data;

@Data
public class AuthResponse {
  String token;
  public AuthResponse(String token) {
    this.token = token;
  }
}
