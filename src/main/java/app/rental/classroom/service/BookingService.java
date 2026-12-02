package app.rental.classroom.service;

import app.rental.classroom.model.Booking;
import app.rental.classroom.model.Classroom;
import app.rental.classroom.model.Equipment;

import java.util.List;

public interface BookingService {
    Booking create(Booking booking);
    Booking findById(long id);
    List<Booking> findAll();
    List<Booking> findByCustomer(long customerId);
    List<Booking> findByClassroom(long classroomId);
    List<Booking> findUpcoming();
    void addComment(long bookingId, long customerId, String comment);
    void cancel(long bookingId, long customerId);
    void update(Booking booking);
    void cancelByAdmin(long bookingId);
    void deleteCustomerBookings(long customerId);
    List<Classroom> searchAvailable(
            java.time.LocalDateTime start,
            java.time.LocalDateTime end,
            int capacity,
            List<Equipment> equipment,
            boolean requireAccessible
    );
}