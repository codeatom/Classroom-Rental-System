package app.rental.classroom.ui;

import app.rental.classroom.model.Classroom;
import app.rental.classroom.model.Equipment;
import app.rental.classroom.model.User;
import app.rental.classroom.service.BookingService;
import app.rental.classroom.service.CustomerService;
import app.rental.classroom.util.DateTimeUtil;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Dashboard for authenticated customers.
 *
 * Customers can only access their own customer records
 * and bookings.
 */
public class CustomerDashboard {

    private BookingService bookingService;

    private final Scanner scanner;
    private final ClassroomMenu classroomMenu;
    private final CustomerMenu customerMenu;
    private final BookingMenu bookingMenu;
    private final CustomerService customerService;

    public CustomerDashboard(
            Scanner scanner,
            ClassroomMenu classroomMenu,
            CustomerMenu customerMenu,
            BookingMenu bookingMenu,
            CustomerService customerService) {

        this.scanner = scanner;
        this.classroomMenu = classroomMenu;
        this.customerMenu = customerMenu;
        this.bookingMenu = bookingMenu;
        this.customerService = customerService;
    }

    public void show(User user) {
        boolean running = true;

        while (running) {

            System.out.println("\n========== CUSTOMER DASHBOARD ==========");
            System.out.println("Logged in as: " + user.getUsername());

            System.out.println("1. View all classrooms");
            System.out.println("2. Search available classrooms");
            System.out.println("3. Book a room");
            System.out.println("4. Add booking comment");
            System.out.println("5. See my bookings");
            System.out.println("6. Cancel my booking");
            System.out.println("7. Update my customer/account information");
            System.out.println("8. Logout");
            System.out.println("0. Delete my account");

            System.out.print("Choice: ");

            try {

                switch (scanner.nextLine()) {
                    case "1" -> classroomMenu.viewAll();

                    case "2" -> search();

                    case "3" -> {
                        long customerId = customerService.findByUserId(user.getId()).getId();
                        bookingMenu.create(user.getId(), customerId);
                    }

                    case "4" -> {
                        long customerId = customerService.findByUserId(user.getId()).getId();
                        bookingMenu.addComment(customerId);
                    }

                    case "5" -> {
                        long customerId = customerService.findByUserId(user.getId()).getId();
                        bookingMenu.customerBookings(customerId);
                    }

                    case "6" -> {
                        long customerId = customerService.findByUserId(user.getId()).getId();
                        bookingMenu.cancelForCustomer(customerId);
                    }

                    case "7" -> customerMenu.updateOwnDetails(user.getId());

                    case "8" -> running = false;

                    case "0" -> {
                        customerMenu.deleteOwnAccount(user.getId());
                        running = false;
                    }

                    default -> System.out.println("Invalid choice.");
                }

            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    /**
     * Searches for classrooms available during a specified period.
     */
    private void search() {
        System.out.println("\n--- SEARCH AVAILABLE CLASSROOMS ---");

        System.out.print("Start (yyyy-MM-dd HH:mm): ");

        var start = DateTimeUtil.parse(scanner.nextLine());

        System.out.print("End (yyyy-MM-dd HH:mm): ");

        var end = DateTimeUtil.parse(scanner.nextLine());

        System.out.print("Required capacity: ");

        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Required equipment (comma-separated): ");

        String equipmentInput = scanner.nextLine();

        var equipment = equipmentInput.isBlank()
                ? Set.<Equipment>of()
                : Arrays.stream(equipmentInput.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(Equipment::valueOf)
                .collect(Collectors.toSet());

        System.out.print("Require accessibility? (yes/no): ");

        boolean accessible = scanner.nextLine().equalsIgnoreCase("yes");

        var results = bookingMenuSearch(
                start,
                end,
                capacity,
                equipment,
                accessible
        );

        if (results.isEmpty()) {
            System.out.println("No available classrooms found.");
        } else {
            System.out.println("\nAvailable classrooms:");
            results.forEach(System.out::println);
        }
    }

    private List<Classroom> bookingMenuSearch(
            LocalDateTime start,
            LocalDateTime end,
            int capacity,
            Set<Equipment> equipment,
            boolean accessible) {

        return bookingService.searchAvailable(
                start,
                end,
                capacity,
                new ArrayList<>(equipment),
                accessible
        );
    }

    public void setBookingService(BookingService bookingService) {
        this.bookingService = bookingService;
    }
}
