package com.ludobos1.config;

import com.ludobos1.jwt.JwtFilter;
import com.ludobos1.services.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.Customizer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Autowired
  private JwtFilter jwtFilter;

  @Autowired
  private UserDetailsServiceImpl userDetailsService;

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET,   "/api/users/*").hasAnyRole("ADMIN","USER")
                    .requestMatchers(HttpMethod.GET, "/api/users/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST,  "/api/users").permitAll()
                    .requestMatchers(HttpMethod.PUT,   "/api/users/*").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE,"/api/users/*").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/event/**").permitAll()
                    .requestMatchers(HttpMethod.DELETE, "/api/event/*").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/event/*").hasAnyRole("ADMIN", "USER")
                    .requestMatchers(HttpMethod.PUT, "/api/event/*").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET,    "/api/registration/**").hasAnyRole("ADMIN","USER")
                    .requestMatchers(HttpMethod.POST,   "/api/registration/**").hasAnyRole("ADMIN","USER")
                    .requestMatchers(HttpMethod.DELETE, "/api/registration/**").hasAnyRole("ADMIN","USER")
                    .anyRequest().authenticated()
            )
            .userDetailsService(userDetailsService)
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
