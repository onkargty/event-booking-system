package com.eventbooking.repository;

import com.eventbooking.entity.Booking;
import com.eventbooking.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByBookingTimeDesc(Long userId);
    long countByStatus(BookingStatus status);
    long countByEventIdAndStatus(Long eventId, BookingStatus status);

    @Query("""
        select e.id as eventId, e.name as eventName,
               sum(case when b.status = :confirmedStatus then 1 else 0 end) as confirmedBookings,
               sum(case when b.status = :cancelledStatus then 1 else 0 end) as cancelledBookings
        from Event e left join Booking b on b.event = e
        group by e.id, e.name
        """)
    List<EventBookingStats> findEventBookingStats(
        @Param("confirmedStatus") BookingStatus confirmedStatus,
        @Param("cancelledStatus") BookingStatus cancelledStatus);

    interface EventBookingStats {
        Long getEventId();
        String getEventName();
        Long getConfirmedBookings();
        Long getCancelledBookings();
    }
}
