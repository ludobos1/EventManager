package com.ludobos1.services;

import com.ludobos1.entity.Event;
import com.ludobos1.entity.Registration;
import com.ludobos1.repositories.RegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegistrationService {
  @Autowired
  private RegistrationRepository registrationRepository;

  public List<Registration> getAllRegistrations() {
    return registrationRepository.findAll();
  }

  public Registration getRegistrationById(Long id) {
    return registrationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Registration not found"));
  }

  public Registration createRegistration(Registration registration) {
    return registrationRepository.save(registration);
  }

  public void deleteRegistration(Long id) {
    registrationRepository.deleteById(id);
  }

  public Page<Event> findEventsByUserId(String username, Pageable pageable) {
    return registrationRepository.findEventsByUserId(username, pageable);
  }
}
