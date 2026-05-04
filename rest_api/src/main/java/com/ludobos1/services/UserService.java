package com.ludobos1.services;

import com.ludobos1.entity.User;
import com.ludobos1.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
  @Autowired
  private UserRepository userRepository;

  public List<User> getAllUsers() {
    return userRepository.findAll();
  }

  public User getUserById(Long id) {
    return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
  }

  public User createUser(User user) {
    return userRepository.save(user);
  }

  public void deleteUser(Long id) {
    userRepository.deleteById(id);
  }

  public User updateUser(Long id, User userDetails) {
    User user = getUserById(id);
    user.setUsername(userDetails.getUsername());
    user.setPassword(userDetails.getPassword());
    return userRepository.save(user);
  }
  public Optional<User> getUserByUsername(String username) {
    return userRepository.findByUsername(username);
  }
}
