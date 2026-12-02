package app.rental.classroom.ui;

import app.rental.classroom.model.*;
import app.rental.classroom.service.*;
import app.rental.classroom.util.DateTimeUtil;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles all console operations related to classroom bookings.
 */
public class BookingMenu {

    private final Scanner scanner;
    private final BookingService bookingService;
    private final ClassroomService classroomService;
    private final CustomerService customerService;

    public BookingMenu(
            Scanner scanner,
            BookingService bookingService,
            ClassroomService classroomService,
            CustomerService customerService) {

        this.scanner = scanner;
        this.bookingService = bookingService;
        this.classroomService = classroomService;
        this.customerService = customerService;
    }

    /**
     * Creates a booking for a customer.
     */
    public void create(long userId, long customerId) {
        System.out.println("\n--- CREATE BOOKING ---");

        System.out.print("Start (yyyy-MM-dd HH:mm): ");
        LocalDateTime start = DateTimeUtil.parse(scanner.nextLine());

        System.out.print("End (yyyy-MM-dd HH:mm): ");
        LocalDateTime end = DateTimeUtil.parse(scanner.nextLine());

        System.out.print("Required seating capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Required equipment (comma-separated): ");
        Set<Equipment> equipment = readEquipment();

        System.out.print("Require disability accessibility? (yes/no): ");
        boolean accessible = readYesNo();

        List<Classroom> available = bookingService.searchAvailable(
                start,
                end,
                capacity,
                new ArrayList<>(equipment),
                accessible
        );

        if (available.isEmpty()) {
            System.out.println("No classrooms meet your requirements.");
            return;
        }

        System.out.println("\nAvailable classrooms:");

        available.forEach(System.out::println);

        System.out.print("\nSelect classroom ID: ");
        long roomId = Long.parseLong(scanner.nextLine());

        boolean validRoom = available.stream()
                .anyMatch(room -> room.getId() == roomId);

        if (!validRoom) {
            System.out.println("Invalid classroom selection.");
            return;
        }

        System.out.print("Optional comments: ");
        String comments = scanner.nextLine();

        Booking booking = new Booking();

        booking.setClassroomId(roomId);
        booking.setCustomerId(customerId);
        booking.setCreatedBy(userId);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setComments(comments);

        bookingService.create(booking);

        System.out.println("Booking created successfully. ID: " + booking.getId());
    }

    /**
     * Creates a booking on behalf of an existing customer.
     */
    public void createForCustomer(long adminId) {
        customerService.findAll().forEach(System.out::println);

        System.out.print("Customer ID: ");
        long customerId = Long.parseLong(scanner.nextLine());

        customerService.findById(customerId);

        create(adminId, customerId);
    }

    public void viewOne() {
        System.out.print("Booking ID: ");
        long id = Long.parseLong(scanner.nextLine());

        System.out.println(bookingService.findById(id));
    }

    public void viewAll() {
        List<Booking> results = bookingService.findUpcoming();

        if (results.isEmpty()) {
            System.out.println("No upcoming bookings.");
            return;
        }

        results.forEach(System.out::println);
    }

    public void update() {
        System.out.print("Booking ID: ");
        long id = Long.parseLong(scanner.nextLine());

        Booking booking = bookingService.findById(id);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            System.out.println("Booking is not active.");
            return;
        }

        System.out.println("1. Change classroom");
        System.out.println("2. Change date/time");
        System.out.println("3. Change comments");
        System.out.println("0. Cancel");

        switch (scanner.nextLine()) {
            case "1" -> {
                classroomService.findAll().forEach(System.out::println);

                System.out.print("New classroom ID: ");
                booking.setClassroomId(Long.parseLong(scanner.nextLine()));
            }

            case "2" -> {
                System.out.print("New start: ");
                booking.setStartTime(DateTimeUtil.parse(scanner.nextLine()));

                System.out.print("New end: ");
                booking.setEndTime(DateTimeUtil.parse(scanner.nextLine()));
            }

            case "3" -> {
                System.out.print("New comments: ");
                booking.setComments(scanner.nextLine());
            }

            default -> {
                return;
            }
        }

        bookingService.update(booking);

        System.out.println("Booking updated successfully.");
    }

    public void cancelForAdmin() {
        System.out.print("Booking ID: ");
        long id = Long.parseLong(scanner.nextLine());

        bookingService.cancelByAdmin(id);

        System.out.println("Booking cancelled.");
    }

    public void customerBookings(long customerId) {
        List<Booking> results = bookingService.findByCustomer(customerId);

        if (results.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        results.forEach(System.out::println);
    }

    public void classroomBookings() {
        System.out.print("Classroom ID: ");
        long id = Long.parseLong(scanner.nextLine());

        bookingService.findByClassroom(id).forEach(System.out::println);
    }

    /**
     * Allows a customer to add or replace comments on their own booking.
     */
    public void addComment(long customerId) {
        customerBookings(customerId);

        System.out.print("Booking ID: ");
        long id = Long.parseLong(scanner.nextLine());

        System.out.print("Comment: ");
        String comment = scanner.nextLine();

        bookingService.addComment(id, customerId, comment);

        System.out.println("Comment saved.");
    }

    /**
     * Allows a customer to cancel only their own reservation.
     */
    public void cancelForCustomer(long customerId) {
        customerBookings(customerId);

        System.out.print("Booking ID to cancel: ");
        long id = Long.parseLong(scanner.nextLine());

        bookingService.cancel(id, customerId);

        System.out.println("Booking cancelled.");
    }

    private Set<Equipment> readEquipment() {
        String value = scanner.nextLine().trim();

        if (value.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(Equipment::valueOf)
                .collect(Collectors.toSet());
    }

    private boolean readYesNo() {
        String value = scanner.nextLine().trim();

        return switch (value.toLowerCase()) {
            case "yes", "y" -> true;
            case "no", "n" -> false;
            default -> throw new IllegalArgumentException("Enter yes or no.");
        };
    }
}