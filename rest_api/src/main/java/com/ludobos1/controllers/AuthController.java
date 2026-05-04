package com.ludobos1.controllers;

import com.ludobos1.entity.User;
import com.ludobos1.jwt.JwtUtil;
import com.ludobos1.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired
  private AuthenticationManager authManager;

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private UserService userService;

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody AuthRequest request) {
    try {
      Authentication auth = authManager.authenticate(
              new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
      String token = jwtUtil.generateToken(request.getUsername());
      return ResponseEntity.ok(new AuthResponse(token));
    } catch (AuthenticationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid login or password");
    }
  }
  @PostMapping("/register")
  public ResponseEntity<?> createUser(@RequestBody User user) {
    if(userService.getUserByUsername(user.getUsername()).isEmpty()) {
      String encodedPassword = passwordEncoder.encode(user.getPassword());
      user.setPassword(encodedPassword);
      List<String> roles = new ArrayList<>();
      roles.add("USER");
      user.setRoles(roles);
      User saved = userService.createUser(user);
      return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    } else {
      return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
    }
  }
}