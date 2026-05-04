package com.ludobos1.controllers;

import com.ludobos1.entity.User;
import com.ludobos1.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

  @Autowired
  private UserService userService;

  @Autowired
  private PasswordEncoder passwordEncoder;

  // GET /api/users
  @GetMapping
  public ResponseEntity<List<User>> getAllUsers() {
    List<User> users = userService.getAllUsers();
    return ResponseEntity.ok(users);
  }

  // GET /api/users/{id}
  @GetMapping("/{id}")
  public ResponseEntity<User> getUserById(@PathVariable("id") Long id) {
      return ResponseEntity.ok(userService.getUserById(id));
  }

  // POST /api/users
  @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
      if(userService.getUserByUsername(user.getUsername()).isEmpty()) {
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        User saved = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
      } else {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
      }
    }

  // PUT /api/users/{id}
  @PutMapping("/{id}")
  public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody User user) {
    String encodedPassword = passwordEncoder.encode(user.getPassword());
    user.setPassword(encodedPassword);
    return ResponseEntity.ok(userService.updateUser(id, user));
  }

  // DELETE /api/users/{id}
  @DeleteMapping("/{id}")
  public ResponseEntity<Object> deleteUser(@PathVariable("id") Long id) {
    userService.deleteUser(id);
    return ResponseEntity.ok().body("User deleted successfully");
  }
}
