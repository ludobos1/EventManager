package com.ludobos1.controllers;

import com.ludobos1.entity.Event;
import com.ludobos1.services.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/event")
public class EventController {
  @Autowired
  private EventService eventService;

  // GET /api/event
  @GetMapping
  public ResponseEntity<Page<Event>> getAllEvents(@RequestParam(name = "page", defaultValue = "0") int page,
                                                  @RequestParam(name = "size", defaultValue = "10") int size,
                                                  @RequestParam(name = "sortBy", defaultValue = "time") String sortBy,
                                                  @RequestParam(name = "type", required = false) String type) {
    System.out.println("getAllEvents");
    Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
    Page<Event> events = eventService.getAllEvents(type, pageable);
    return ResponseEntity.ok(events);
  }

  // GET /api/event/{id}
  @GetMapping("/{id}")
  public ResponseEntity<Event> getEventById(@PathVariable("id") Long id) {
    return ResponseEntity.ok(eventService.getEventById(id));
  }

  // POST /api/event
  @PostMapping
  public ResponseEntity<Event> createEvent(@RequestBody Event event) {
    System.out.println("createEvent");
    Event saved = eventService.createEvent(event);
    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
  }

  // PUT /api/event/{id}
  @PutMapping("/{id}")
  public ResponseEntity<Event> updateEvent(@PathVariable("id") Long id, @RequestBody Event event) {
    return ResponseEntity.ok(eventService.updateEvent(id, event));
  }

  // DELETE /api/event/{id}
  @DeleteMapping("/{id}")
  public ResponseEntity<Object> deleteEvent(@PathVariable("id") Long id) {
    eventService.deleteEvent(id);
    return ResponseEntity.ok().body("Event deleted successfully");
  }
}
