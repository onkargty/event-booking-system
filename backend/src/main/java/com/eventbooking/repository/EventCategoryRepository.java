package com.eventbooking.repository;

import com.eventbooking.entity.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EventCategoryRepository extends JpaRepository<EventCategory, Long> {
    Optional<EventCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
