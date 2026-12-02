package app.rental.classroom.ui;

import app.rental.classroom.model.*;
import app.rental.classroom.service.*;
import app.rental.classroom.util.DateTimeUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controls public navigation and authenticated customer sessions.
 */
public class ConsoleMenu {

    private final Scanner scanner;
    private final ClassroomMenu classroomMenu;
    private final CustomerMenu customerMenu;
    private final BookingMenu bookingMenu;
    private final AuthenticationService authenticationService;
    private final CustomerService customerService;
    private final CustomerDashboard customerDashboard;
    private final AdminMenu adminMenu;
    private final SuperAdminMenu superAdminMenu;
    private final BookingService bookingService;

    public ConsoleMenu(
            Scanner scanner,
            ClassroomMenu classroomMenu,
            CustomerMenu customerMenu,
            BookingMenu bookingMenu,
            AuthenticationService authenticationService,
            CustomerService customerService,
            CustomerDashboard customerDashboard,
            AdminMenu adminMenu,
            SuperAdminMenu superAdminMenu,
            BookingService bookingService) {

        this.scanner = scanner;
        this.classroomMenu = classroomMenu;
        this.customerMenu = customerMenu;
        this.bookingMenu = bookingMenu;
        this.authenticationService = authenticationService;
        this.customerService = customerService;
        this.customerDashboard = customerDashboard;
        this.adminMenu = adminMenu;
        this.superAdminMenu = superAdminMenu;
        this.bookingService = bookingService;
    }

    /**
     * Displays the public menu until the application is closed.
     */
    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("\n==================================");
            System.out.println("       CLASSROOM RENTAL SYSTEM");
            System.out.println("==================================");

            System.out.println("1. View all classrooms");
            System.out.println("2. Search available classrooms");
            System.out.println("3. Login to book a room");
            System.out.println("4. Create account");
            System.out.println("0. Exit");

            System.out.print("Choice: ");

            try {

                switch (scanner.nextLine()) {
                    case "1" -> classroomMenu.viewAll();

                    case "2" -> searchAvailable();

                    case "3" -> login();

                    case "4" -> {
                        customerMenu.register();
                        login();
                    }

                    case "0" -> running = false;

                    default -> System.out.println("Invalid choice.");
                }

            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }

        System.out.println("Thank you for using the system.");
    }

    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            User user = authenticationService.login(username, password);

            System.out.println("\nWelcome, " + user.getUsername() + "!");

            switch (user.getRole()) {
                case SUPER_ADMIN -> superAdminMenu.show(user);

                case ADMIN -> adminMenu.show(user);

                case CUSTOMER -> customerDashboard.show(user);

            }

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private void searchAvailable() {
        System.out.print("Start (yyyy-MM-dd HH:mm): ");
        var start = DateTimeUtil.parse(scanner.nextLine());

        System.out.print("End (yyyy-MM-dd HH:mm): ");
        var end = DateTimeUtil.parse(scanner.nextLine());

        System.out.print("Required capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Equipment (comma-separated): ");
        String input = scanner.nextLine();

        var equipment = input.isBlank()
                ? Set.<Equipment>of()
                : Arrays.stream(input.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(Equipment::valueOf)
                .collect(Collectors.toSet());

        System.out.print("Require accessibility? (yes/no): ");
        boolean isAccessible = scanner.nextLine().equalsIgnoreCase("yes");

        bookingService.searchAvailable(
                start,
                end,
                capacity,
                new ArrayList<>(equipment),
                isAccessible)
                .forEach(System.out::println);
    }
}