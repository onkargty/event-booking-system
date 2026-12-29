package com.eventbooking.repository;

import com.eventbooking.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {
    boolean existsByCategory_Id(Long categoryId);
    boolean existsByNameIgnoreCase(String name);
    List<Event> findByOrganizer_IdOrderByEventDateAsc(Long organizerId);
    Optional<Event> findByIdAndOrganizer_Id(Long id, Long organizerId);
    long countByActiveTrueAndEventDateAfter(LocalDateTime eventDate);

    @Query("""
        select e from Event e
        where e.active = true
          and (:search is null or lower(e.name) like lower(concat('%', :search, '%')) or lower(e.venue) like lower(concat('%', :search, '%')))
          and (:categoryId is null or e.category.id = :categoryId)
          and (:date is null or (e.eventDate >= :date and e.eventDate < :dateEnd))
        order by e.eventDate asc
    """)
    List<Event> search(@Param("search") String search, @Param("categoryId") Long categoryId,
                       @Param("date") LocalDateTime date, @Param("dateEnd") LocalDateTime dateEnd);
}
