package app.rental.classroom.ui;

import app.rental.classroom.model.User;
import app.rental.classroom.service.AuthenticationService;

import java.util.Scanner;

/**
 * Super administrator dashboard.
 *
 * Inherits all administrative capabilities and can
 * additionally create administrator accounts.
 */
public class SuperAdminMenu extends AdminMenu {

    private final AuthenticationService authenticationService;

    public SuperAdminMenu(
            Scanner scanner,
            ClassroomMenu classroomMenu,
            CustomerMenu customerMenu,
            BookingMenu bookingMenu,
            AuthenticationService authenticationService) {

        super(scanner, classroomMenu, customerMenu, bookingMenu);
        this.authenticationService = authenticationService;
    }

    @Override
    public void show(User user) {
        boolean running = true;

        while (running) {

            System.out.println("\n========== SUPER ADMIN MENU ==========");
            System.out.println("Logged in as: " + user.getUsername());

            System.out.println("1. Manage Customers");
            System.out.println("2. Manage Bookings");
            System.out.println("3. Manage Classrooms");
            System.out.println("4. Create administrator");
            System.out.println("5. Logout");
            System.out.println("0. Exit application");

            System.out.print("Choice: ");

            switch (scanner.nextLine()) {

                case "1" -> manageCustomers();

                case "2" -> manageBookings(user);

                case "3" -> manageClassrooms();

                case "4" -> createAdmin();

                case "5" -> running = false;

                case "0" -> System.exit(0);

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Only the super administrator can create administrators.
     */
    private void createAdmin() {
        System.out.println("\n--- CREATE ADMINISTRATOR ---");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        authenticationService.registerAdmin(username, password);

        System.out.println("Administrator created successfully.");
    }
}
