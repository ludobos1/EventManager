package com.ludobos1.services;

import com.ludobos1.entity.Event;
import com.ludobos1.repositories.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {
  @Autowired
  private EventRepository eventRepository;

  public Page<Event> getAllEvents(String type, Pageable pageable) {
    if (type == null || type.isBlank()) {
      return eventRepository.findAll(pageable);
    }
    return eventRepository.findByType(type, pageable);
  }

  public Event getEventById(Long id) {
    return eventRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Event not found"));
  }

  public Event createEvent(Event event) {
    return eventRepository.save(event);
  }

  public void deleteEvent(Long id) {
    eventRepository.deleteById(id);
  }

  public Event updateEvent(Long id, Event eventDetails) {
    Event event = getEventById(id);
    event.setTitle(eventDetails.getTitle());
    event.setTime(eventDetails.getTime());
    event.setDescription(eventDetails.getDescription());
    return eventRepository.save(event);
  }
}
