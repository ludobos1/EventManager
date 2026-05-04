package com.ludobos1;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ludobos1.controllers.AuthController;
import com.ludobos1.controllers.AuthRequest;
import com.ludobos1.controllers.UserController;
import com.ludobos1.entity.User;
import com.ludobos1.jwt.JwtUtil;
import com.ludobos1.repositories.UserRepository;
import com.ludobos1.services.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.util.Assert;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private UserController userController;

  @Autowired
  private AuthController authController;

  User user;

  @BeforeAll
  void setup() {
    userRepository.findByUsername("admin").ifPresent(userRepository::delete);
    userRepository.findByUsername("user").ifPresent(userRepository::delete);
    userRepository.findByUsername("newUser").ifPresent(userRepository::delete);
    userRepository.findByUsername("newUser2").ifPresent(userRepository::delete);
    userRepository.findByUsername("newUser3").ifPresent(userRepository::delete);

    User admin = new User();
    admin.setUsername("admin");
    admin.setPassword("secret");
    admin.setRoles(List.of("ADMIN"));

    user = new User();
    user.setUsername("user");
    user.setPassword("secretpass");
    user.setRoles(List.of("USER"));

    userController.createUser(user);
    userController.createUser(admin);
  }

  @Test
  void shouldGenerateTokenWithAdminRole() {
    String token = jwtUtil.generateToken("admin");

    assertNotNull(token);
    System.out.println("Token: " + token);
  }

  @Test
  void shouldReturnAllUsersWhenAuthorized() throws Exception {
    String token = jwtUtil.generateToken("admin");

    mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
  }

  @Test
  void shouldNotReturnAllUsersWhenIsUser() throws Exception {
    String token = jwtUtil.generateToken("user");

    mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
  }

  @Test
  void shouldNotReturnAllUsersWhenNotAuthorized() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.get("/api/users"))
            .andExpect(status().isForbidden());
  }
  @Test
  void shouldReturnUserWhenAuthorized() throws Exception {
    String token = jwtUtil.generateToken("user");
    String cmd = "/api/users/" + user.getId();
    System.out.println("cmd: " + cmd);
    mockMvc.perform(MockMvcRequestBuilders.get(cmd)
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
  }

  @Test
  void shouldNotDeleteUserWhenNotAdmin() throws Exception {
    String token = jwtUtil.generateToken("user");
    mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/"+user.getId())
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
  }

  @Test
  void shouldLogIn() throws Exception {
    AuthRequest authRequest = new AuthRequest();
    authRequest.setUsername("admin");
    authRequest.setPassword("secret");
    mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new ObjectMapper().writeValueAsString(authRequest)))
            .andExpect(status().isOk());
  }

  @Test
  void sholdNotLogIn() throws Exception {
    AuthRequest authRequest = new AuthRequest();
    authRequest.setUsername("wrongadmin");
    authRequest.setPassword("secret");
    mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new ObjectMapper().writeValueAsString(authRequest)))
            .andExpect(status().isUnauthorized());
  }
  @Test
  void shouldNotLogIn2() throws Exception {
    AuthRequest authRequest = new AuthRequest();
    authRequest.setUsername("admin");
    authRequest.setPassword("wrongsecret");
    mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new ObjectMapper().writeValueAsString(authRequest)))
            .andExpect(status().isUnauthorized());
  }

  @Test
  void shouldRegisterUser() throws Exception {
    User newUser = new User();
    newUser.setUsername("newUser");
    newUser.setPassword("secret");
    mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/register")
    .contentType(MediaType.APPLICATION_JSON)
            .content(new ObjectMapper().writeValueAsString(newUser)))
            .andExpect(status().isCreated());
    assertNotNull(userRepository.findByUsername(newUser.getUsername()));
      AuthRequest authRequest = new AuthRequest();
      authRequest.setUsername("newUser");
      authRequest.setPassword("secret");
    mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new ObjectMapper().writeValueAsString(authRequest)))
            .andExpect(status().isOk());
  }

  @Test
  void shouldNotRegisterUser() throws Exception {
    User newUser = new User();
    newUser.setUsername("newUser2");
    newUser.setPassword("secret");
    authController.createUser(newUser);
    mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/register")
    .contentType(MediaType.APPLICATION_JSON)
            .content(new ObjectMapper().writeValueAsString(newUser)))
            .andExpect(status().isConflict());
  }

  @Test
  void shouldDeleteUser() throws Exception {
    String token = jwtUtil.generateToken("admin");
    User newUser = new User();
    newUser.setUsername("newUser3");
    newUser.setPassword("secret");
    authController.createUser(newUser);
    assertNotNull(userRepository.findByUsername("newUser3"));
    mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/" + newUser.getId())
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    assertTrue(userRepository.findByUsername("newUser3").isEmpty());
  }

  @Test
  void shouldRejectTokenWithTamperedExpiration() throws Exception {
    String token = jwtUtil.generateTokenForTest("admin", Duration.ofSeconds(1));

    Thread.sleep(2000);

    String[] parts = token.split("\\.");
    System.out.println("part0: " + parts[0]);
    System.out.println("part1: " + parts[1]);
    System.out.println("part2: " + parts[2]);
    String header = parts[0];
    String payload = new String(Base64.getUrlDecoder().decode(parts[1]));

    ObjectMapper mapper = new ObjectMapper();
    Map<String, Object> claims = mapper.readValue(payload, new TypeReference<>() {});
    claims.put("exp", Instant.now().plus(Duration.ofHours(1)).getEpochSecond());

    String newPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(claims));

    String tamperedToken = header + "." + newPayload + "." + parts[2];

    mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                    .header("Authorization", "Bearer " + tamperedToken))
            .andExpect(status().isUnauthorized());
  }

  @Test
  void TryChangingAlg() throws Exception {
    String token = jwtUtil.generateToken("admin");
    String[] parts = token.split("\\.");
    String header = parts[0];
    String headerDec = new String(Base64.getUrlDecoder().decode(header));
    ObjectMapper mapper = new ObjectMapper();
    Map<String, Object> claims = mapper.readValue(headerDec, new TypeReference<>() {});
    claims.put("alg", "HS512");
    String newHeader = Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(claims));
    String newToken = newHeader + "." + parts[1] + "." + parts[2];
    mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
            .header("Authorization", "Bearer " + newToken))
            .andExpect(status().isUnauthorized());
  }


  @Test
  void shouldReturnErrorWhenAuthorized() throws Exception {
    String token = jwtUtil.generateToken("user");
    mockMvc.perform(MockMvcRequestBuilders.get("/api/users/1")
                    .header("Authorization", "Bearer " + token))
            .andDo(print())
            .andExpect(status().is5xxServerError());
  }
}
