package com.ludobos1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ludobos1.controllers.UserController;
import com.ludobos1.entity.Event;
import com.ludobos1.entity.Registration;
import com.ludobos1.entity.User;
import com.ludobos1.jwt.JwtUtil;
import com.ludobos1.repositories.EventRepository;
import com.ludobos1.repositories.RegistrationRepository;
import com.ludobos1.repositories.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
@AutoConfigureMockMvc
public class RegisterControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private EventRepository eventRepository;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private RegistrationRepository registrationRepository;
  User user;
  User user1;

  @Autowired
  UserController userController;

  @BeforeAll
  void setup() {
    registrationRepository.deleteAll();
    eventRepository.findByTitle("Title 10").ifPresent(eventRepository::delete);
    userRepository.findByUsername("registrationUser").ifPresent(userRepository::delete);
    userRepository.findByUsername("registrationUser1").ifPresent(userRepository::delete);

    user = new User();
    user.setUsername("registrationUser");
    user.setPassword("secretpass");
    user.setRoles(List.of("USER"));

    user1 = new User();
    user1.setUsername("registrationUser1");
    user1.setPassword("secretpass");
    user1.setRoles(List.of("USER"));

    userController.createUser(user1);
    userController.createUser(user);

    Event e1 = new Event();
    e1.setTime(LocalDateTime.now());
    e1.setTitle("Title 10");
    e1.setType("rock");

    eventRepository.save(e1);
  }

  @Test
  void shouldRegisterUserForHisId() throws Exception{
    String token = jwtUtil.generateToken("registrationUser");
    Registration registration = new Registration();
    registration.setUser(user);
    registration.setEvent(eventRepository.findByTitle("Title 10").orElseThrow());
    mockMvc.perform(MockMvcRequestBuilders.post("/api/registration")
                    .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registration)))
            .andExpect(status().isCreated());
  }

  @Test
  void shouldNotRegisterUserForNotHisId() throws Exception{
    String token = jwtUtil.generateToken("registrationUser");
    Registration registration = new Registration();
    registration.setUser(user1);
    registration.setEvent(eventRepository.findByTitle("Title 10").orElseThrow());
    mockMvc.perform(MockMvcRequestBuilders.post("/api/registration")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(registration)))
            .andExpect(status().isForbidden());
  }
}
