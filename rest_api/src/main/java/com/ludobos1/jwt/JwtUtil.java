package com.ludobos1.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.ludobos1.entity.User;
import com.ludobos1.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {
  @Value("${jwt.secret}")
  private String SECRET;

  @Value("${jwt.expiration}")
  private long expiration;

  @Autowired
  private UserRepository userRepository;

  public String generateToken(String username) {
    User user = userRepository.findByUsername(username).orElseThrow();

    List<String> roles = user.getRoles();

    return JWT.create()
            .withClaim("roles", roles)
            .withSubject(username)
            .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
            .sign(Algorithm.HMAC256(SECRET));
  }

  public String generateTokenForTest(String username, Duration expiration) {
    User user = userRepository.findByUsername(username).orElseThrow();

    List<String> roles = user.getRoles();

    return JWT.create()
            .withClaim("roles", roles)
            .withSubject(username)
            .withExpiresAt(new Date(System.currentTimeMillis() + expiration.toMillis()))
            .sign(Algorithm.HMAC256(SECRET));
  }

  public String validateTokenAndRetrieveSubject(String token) {
    return JWT.require(Algorithm.HMAC256(SECRET))
            .build()
            .verify(token)
            .getSubject();
  }
  public List<String> getRoles(String token) {
    DecodedJWT jwt = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
    return jwt.getClaim("roles").asList(String.class);
  }
}
