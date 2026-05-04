package com.ludobos1.controllers;

import com.ludobos1.entity.Event;
import com.ludobos1.entity.Registration;
import com.ludobos1.entity.User;
import com.ludobos1.services.EventService;
import com.ludobos1.repositories.RegistrationRepository;
import com.ludobos1.services.RegistrationService;
import com.ludobos1.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/registration")
public class RegistrationController {
  @Autowired
  private RegistrationService registrationService;
  @Autowired
  private UserService userService;
  @Autowired
  private EventService eventService;

  @GetMapping
  public ResponseEntity<List<Registration>> findAll() {
    List<Registration> registrations = registrationService.getAllRegistrations();
    return ResponseEntity.ok(registrations);
  }

  @GetMapping("/{id}")
  public ResponseEntity<Registration> findById(@PathVariable(name = "id") Long id) {
    return ResponseEntity.ok(registrationService.getRegistrationById(id));
  }

  @PostMapping
  public ResponseEntity<Object> register(@RequestBody Map<String, Long> payload) {
    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    User user = userService.getUserByUsername(username)
            .orElseThrow(() -> new RuntimeException("Użytkownik nie istnieje"));

    Long eventId = payload.get("eventId");
    Event event = eventService.getEventById(eventId);

    Registration registration = new Registration();
    registration.setUser(user);
    registration.setEvent(event);

    Registration saved = registrationService.createRegistration(registration);
    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Object> delete(@PathVariable("id") Long id) {
    registrationService.deleteRegistration(id);
    return ResponseEntity.ok().body("registration deleted");
  }
  @GetMapping("/user/{username}")
  public ResponseEntity<Page<Event>> getEventsForUser(
          @PathVariable("username") String username,
          @RequestParam(name = "page", defaultValue = "0") int page,
          @RequestParam(name = "size", defaultValue = "10") int size,
          @RequestParam(name = "sortBy", defaultValue = "event.time") String sortBy
  ) {
    System.out.println(username);
    Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
    Page<Event> events = registrationService.findEventsByUserId(username, pageable);
    return ResponseEntity.ok(events);
  }
}
