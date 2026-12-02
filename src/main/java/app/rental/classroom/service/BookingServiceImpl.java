package app.rental.classroom.service;

import app.rental.classroom.exception.BookingConflictException;
import app.rental.classroom.exception.InvalidBookingException;
import app.rental.classroom.model.*;
import app.rental.classroom.repository.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ClassroomService classroomService;
    private final CustomerService customerService;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              ClassroomService classroomService,
                              CustomerService customerService) {
        this.bookingRepository = bookingRepository;
        this.classroomService = classroomService;
        this.customerService = customerService;
    }

    @Override
    public Booking create(Booking booking) {
        validate(booking, 0);
        return bookingRepository.save(booking);
    }

    private void validate(Booking booking, long excludedId) {
        if (booking.getStartTime() == null ||
                booking.getEndTime() == null) {
            throw new InvalidBookingException("Booking dates are required.");
        }

        if (!booking.getStartTime().isBefore(booking.getEndTime())) {
            throw new InvalidBookingException("End time must be after start time.");
        }

        if (!booking.getStartTime().isAfter(LocalDateTime.now())) {
            throw new InvalidBookingException("Bookings must be in the future.");
        }

        // Check the requested classroom exists and is active.
        Classroom room = classroomService.findById(booking.getClassroomId());

        if (!room.isActive()) {
            throw new InvalidBookingException("Classroom is not available for rental.");
        }

        customerService.findById(booking.getCustomerId());

        // SQL overlap rule:
        // Existing start < requested end AND existing end > requested start.
        if (bookingRepository.hasConflict(
                booking.getClassroomId(),
                booking.getStartTime(),
                booking.getEndTime(),
                excludedId)) {
            throw new BookingConflictException(
                    "This classroom is already booked during that period.");
        }
    }

    @Override
    public Booking findById(long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new InvalidBookingException("Booking not found."));
    }

    @Override
    public List<Booking> findAll() {
        return bookingRepository.findAll().stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }

    @Override
    public List<Booking> findByCustomer(long customerId) {
        return bookingRepository.findByCustomer(customerId).stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }

    @Override
    public List<Booking> findByClassroom(long classroomId) {
        return bookingRepository.findByClassroom(classroomId).stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }

    @Override
    public List<Booking> findUpcoming() {
        return bookingRepository.findUpcoming().stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }

    @Override
    public void addComment(long bookingId,
                           long customerId, String comment) {
        Booking booking = findById(bookingId);

        if (booking.getCustomerId() != customerId) {
            throw new SecurityException(
                    "You cannot modify another customer's booking.");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new InvalidBookingException(
                    "Cancelled bookings cannot be modified.");
        }

        booking.setComments(comment);
        bookingRepository.update(booking);
    }

    @Override
    public void cancel(long bookingId, long customerId) {
        Booking booking = findById(bookingId);

        if (booking.getCustomerId() != customerId) {
            throw new SecurityException(
                    "You cannot cancel another customer's booking.");
        }

        bookingRepository.cancel(bookingId);
    }

    @Override
    public void update(Booking booking) {
        Booking existing = findById(booking.getId());

        booking.setCustomerId(existing.getCustomerId());
        booking.setCreatedBy(existing.getCreatedBy());

        validate(booking, booking.getId());

        bookingRepository.update(booking);
    }

    @Override
    public void cancelByAdmin(long bookingId) {
        findById(bookingId);
        bookingRepository.cancel(bookingId);
    }

    @Override
    public void deleteCustomerBookings(long customerId) {
        // Cancel active bookings rather than destroying booking history.
        findByCustomer(customerId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .forEach(b -> bookingRepository.cancel(b.getId()));
    }

    @Override
    public List<Classroom> searchAvailable(
            LocalDateTime start,
            LocalDateTime end,
            int capacity,
            List<Equipment> equipment,
            boolean requireAccessible) {

        if (start == null || end == null ||
                !start.isBefore(end) ||
                !start.isAfter(LocalDateTime.now())) {
            throw new InvalidBookingException(
                    "Invalid booking date or time.");
        }

        return classroomService.search(capacity, equipment, requireAccessible)
                .stream()
                .filter(room -> !bookingRepository.hasConflict(
                        room.getId(), start, end, 0))
                .sorted(Comparator
                        .comparingInt(Classroom::getCapacity)
                        .thenComparing(Classroom::getName))
                .toList();
    }
}