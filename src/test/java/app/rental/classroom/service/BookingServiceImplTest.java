package app.rental.classroom.service;

import app.rental.classroom.exception.BookingConflictException;
import app.rental.classroom.exception.InvalidBookingException;
import app.rental.classroom.model.*;
import app.rental.classroom.repository.BookingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ClassroomService classroomService;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = new Booking();
        booking.setId(1);
        booking.setClassroomId(10);
        booking.setCustomerId(20);
        booking.setCreatedBy(30);
        booking.setStartTime(LocalDateTime.now().plusDays(2));
        booking.setEndTime(LocalDateTime.now().plusDays(2).plusHours(2));
        booking.setComments("Test booking");
    }

    private void mockValidBooking() {
        Classroom classroom = new Classroom(
                10, "Room A", 20,
                Set.of(Equipment.PROJECTOR),
                true, true
        );

        when(classroomService.findById(10)).thenReturn(classroom);
        when(customerService.findById(20))
                .thenReturn(new Individual());
        when(bookingRepository.hasConflict(
                eq(10L), any(), any(), eq(0L)))
                .thenReturn(false);
    }

    @Test
    void createBookingSuccessfully() {
        mockValidBooking();

        when(bookingRepository.save(booking))
                .thenReturn(booking);

        Booking result = bookingService.create(booking);

        assertNotNull(result);
        assertEquals(1, result.getId());

        verify(bookingRepository).save(booking);
    }

    @Test
    void createBookingWithMissingDatesThrowsException() {
        booking.setStartTime(null);

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.create(booking)
        );

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBookingWithEndBeforeStartThrowsException() {
        booking.setEndTime(booking.getStartTime().minusHours(1));

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.create(booking)
        );
    }

    @Test
    void createBookingWithEqualStartAndEndThrowsException() {
        booking.setEndTime(booking.getStartTime());

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.create(booking)
        );
    }

    @Test
    void createBookingInThePastThrowsException() {
        booking.setStartTime(LocalDateTime.now().minusDays(1));
        booking.setEndTime(LocalDateTime.now().plusHours(1));

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.create(booking)
        );
    }

    @Test
    void createBookingInInactiveClassroomThrowsException() {
        Classroom inactiveRoom = new Classroom(
                10, "Room A", 20,
                Set.of(), false, false
        );

        when(classroomService.findById(10))
                .thenReturn(inactiveRoom);

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.create(booking)
        );

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBookingWithConflictThrowsException() {
        when(classroomService.findById(10))
                .thenReturn(new Classroom(
                        10, "Room A", 20,
                        Set.of(), false, true
                ));

        when(customerService.findById(20))
                .thenReturn(new Individual());

        when(bookingRepository.hasConflict(
                eq(10L), any(), any(), eq(0L)))
                .thenReturn(true);

        assertThrows(
                BookingConflictException.class,
                () -> bookingService.create(booking)
        );

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void findByIdSuccessfully() {
        when(bookingRepository.findById(1))
                .thenReturn(Optional.of(booking));

        Booking result = bookingService.findById(1);

        assertEquals(1, result.getId());
    }

    @Test
    void findByIdWhenBookingDoesNotExistThrowsException() {
        when(bookingRepository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.findById(999)
        );
    }

    @Test
    void cancelBookingSuccessfully() {
        when(bookingRepository.findById(1))
                .thenReturn(Optional.of(booking));

        booking.setStatus(BookingStatus.CONFIRMED);

        bookingService.cancelByAdmin(1);

        verify(bookingRepository).cancel(1);
    }

    @Test
    void customerCannotCancelAnotherCustomersBooking() {
        booking.setCustomerId(20);

        when(bookingRepository.findById(1))
                .thenReturn(Optional.of(booking));

        assertThrows(
                SecurityException.class,
                () -> bookingService.cancel(1, 99)
        );

        verify(bookingRepository, never()).cancel(anyLong());
    }

    @Test
    void customerCannotModifyAnotherCustomersBooking() {
        when(bookingRepository.findById(1))
                .thenReturn(Optional.of(booking));

        assertThrows(
                SecurityException.class,
                () -> bookingService.addComment(1, 99, "Test comment")
        );

        verify(bookingRepository, never()).update(any());
    }

    @Test
    void customerCanAddCommentToOwnBooking() {
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(1))
                .thenReturn(Optional.of(booking));

        bookingService.addComment(1, 20, "Updated comment");

        assertEquals("Updated comment", booking.getComments());

        verify(bookingRepository).update(booking);
    }

    @Test
    void cancelledBookingCannotReceiveComment() {
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(1))
                .thenReturn(Optional.of(booking));

        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.addComment(1, 20, "Comment")
        );

        verify(bookingRepository, never()).update(any());
    }

    @Test
    void searchAvailableRejectsInvalidDates() {
        assertThrows(
                InvalidBookingException.class,
                () -> bookingService.searchAvailable(
                        LocalDateTime.now().plusDays(2),
                        LocalDateTime.now().plusDays(1),
                        10,
                        List.of(),
                        false
                )
        );

        verifyNoInteractions(classroomService);
    }

    @Test
    void searchAvailableReturnsOnlyAvailableClassrooms() {
        Classroom room1 = new Classroom(
                1, "Room A", 20, Set.of(), false, true
        );

        Classroom room2 = new Classroom(
                2, "Room B", 30, Set.of(), false, true
        );

        when(classroomService.search(10, List.of(), false))
                .thenReturn(List.of(room1, room2));

        when(bookingRepository.hasConflict(
                eq(1L), any(), any(), eq(0L)))
                .thenReturn(true);

        when(bookingRepository.hasConflict(
                eq(2L), any(), any(), eq(0L)))
                .thenReturn(false);

        List<Classroom> result = bookingService.searchAvailable(
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(2).plusHours(2),
                10,
                List.of(),
                false
        );

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getId());
    }
}
