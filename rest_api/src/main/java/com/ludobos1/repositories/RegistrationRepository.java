package com.ludobos1.repositories;

import com.ludobos1.entity.Event;
import com.ludobos1.entity.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
  public void deleteAllByEvent(Event event);
  @Query("SELECT e FROM Registration r JOIN r.event e WHERE r.user.username = :username")
  Page<Event> findEventsByUserId(@Param("username") String username, Pageable pageable);
}
