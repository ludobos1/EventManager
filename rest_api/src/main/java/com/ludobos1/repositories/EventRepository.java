package com.ludobos1.repositories;

import com.ludobos1.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
  Page<Event> findAll(Pageable pageable);
  Page<Event> findByType(String type, Pageable pageable);
  Optional<Event> findByTitle(String title);
}
