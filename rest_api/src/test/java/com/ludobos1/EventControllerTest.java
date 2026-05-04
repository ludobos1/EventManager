package com.ludobos1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ludobos1.controllers.UserController;
import com.ludobos1.entity.Event;
import com.ludobos1.entity.User;
import com.ludobos1.jwt.JwtUtil;
import com.ludobos1.repositories.EventRepository;
import com.ludobos1.repositories.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
@AutoConfigureMockMvc
public class EventControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private EventRepository eventRepository;

  @Autowired
  private UserRepository userRepository;

  User user;
  @Autowired
  private UserController userController;

  @BeforeAll
  void setup() {
    eventRepository.findByTitle("Title 1").ifPresent(eventRepository::delete);
    eventRepository.findByTitle("Title 2").ifPresent(eventRepository::delete);
    eventRepository.findByTitle("Title 3").ifPresent(eventRepository::delete);
    eventRepository.findByTitle("Title 4").ifPresent(eventRepository::delete);
    Event e1 = new Event();
    e1.setTime(LocalDateTime.now());
    e1.setTitle("Title 1");
    e1.setType("rock");
    Event e2 = new Event();
    e2.setTime(LocalDateTime.now().plusDays(1));
    e2.setTitle("Title 2");
    e2.setType("classical");
    Event e3 = new Event();
    e3.setTime(LocalDateTime.now().plusDays(2));
    e3.setTitle("Title 3");
    e3.setType("classical");
    Event e4 = new Event();
    e4.setTime(LocalDateTime.now().plusDays(3));
    e4.setTitle("Title 4");
    e4.setType("classical");
    eventRepository.save(e1);
    eventRepository.save(e2);
    eventRepository.save(e3);
    eventRepository.save(e4);

    userRepository.findByUsername("eventUser").ifPresent(userRepository::delete);

    user = new User();
    user.setUsername("eventUser");
    user.setPassword("secretpass");
    user.setRoles(List.of("USER"));

    userController.createUser(user);
  }

  @Test
  void shouldReturnPaginatedEvents() throws Exception {
    String token = jwtUtil.generateToken("eventUser");
    mockMvc.perform(MockMvcRequestBuilders.get("/api/event")
                    .header("Authorization", "Bearer " + token)
                    .param("page", "0")
                    .param("size", "2")
                    .param("sortBy", "time"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(2));
  }

  @Test
  void shouldReturnPaginatedEventsByType() throws Exception {
    String token = jwtUtil.generateToken("eventUser");
    mockMvc.perform(MockMvcRequestBuilders.get("/api/event")
                    .header("Authorization", "Bearer " + token)
                    .param("page", "0")
                    .param("size", "3")
                    .param("sortBy", "time")
                    .param("type", "classical"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(3));
  }

}
