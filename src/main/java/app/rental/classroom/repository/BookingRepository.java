package app.rental.classroom.repository;

import app.rental.classroom.model.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(long id);
    List<Booking> findAll();
    List<Booking> findByCustomer(long customerId);
    List<Booking> findByClassroom(long classroomId);
    List<Booking> findUpcoming();
    boolean hasConflict(long classroomId, LocalDateTime start,
                        LocalDateTime end, long excludedBookingId);
    void update(Booking booking);
    void cancel(long id);
}
