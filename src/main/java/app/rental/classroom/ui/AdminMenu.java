package app.rental.classroom.ui;

import app.rental.classroom.model.User;

import java.util.Scanner;

/**
 * Main administrative dashboard.
 */
public class AdminMenu {

    protected final Scanner scanner;
    protected final ClassroomMenu classroomMenu;
    protected final CustomerMenu customerMenu;
    protected final BookingMenu bookingMenu;

    public AdminMenu(
            Scanner scanner,
            ClassroomMenu classroomMenu,
            CustomerMenu customerMenu,
            BookingMenu bookingMenu) {

        this.scanner = scanner;
        this.classroomMenu = classroomMenu;
        this.customerMenu = customerMenu;
        this.bookingMenu = bookingMenu;
    }

    public void show(User user) {
        boolean running = true;

        while (running) {

            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("Logged in as: " + user.getUsername());

            System.out.println("1. Manage Customers");
            System.out.println("2. Manage Bookings");
            System.out.println("3. Manage Classrooms");
            System.out.println("4. Logout");
            System.out.println("0. Exit application");

            System.out.print("Choice: ");

            switch (scanner.nextLine()) {

                case "1" -> manageCustomers();

                case "2" -> manageBookings(user);

                case "3" -> manageClassrooms();

                case "4" -> running = false;

                case "0" -> System.exit(0);

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * D. Manage Customers
     */
    protected void manageCustomers() {
        boolean running = true;

        while (running) {
            System.out.println("\n========== MANAGE CUSTOMERS ==========");

            System.out.println("1. View a customer");
            System.out.println("2. View all customers");
            System.out.println("3. Create customer");
            System.out.println("4. Update customer information");
            System.out.println("5. Delete customer");
            System.out.println("0. Back");

            System.out.print("Choice: ");

            switch (scanner.nextLine()) {
                case "1" -> customerMenu.viewOne();

                case "2" -> customerMenu.viewAll();

                case "3" -> customerMenu.createOnBehalf();

                case "4" -> customerMenu.update();

                case "5" -> customerMenu.delete();

                case "0" -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * E. Manage Bookings
     */
    protected void manageBookings(User user) {
        boolean running = true;

        while (running) {
            System.out.println("\n========== MANAGE BOOKINGS ==========");

            System.out.println("1. Create booking for customer");
            System.out.println("2. View a booking");
            System.out.println("3. View all bookings");
            System.out.println("4. Update booking");
            System.out.println("5. Delete/cancel booking");
            System.out.println("0. Back");

            System.out.print("Choice: ");

            switch (scanner.nextLine()) {
                case "1" -> bookingMenu.createForCustomer(user.getId());

                case "2" -> bookingMenu.viewOne();

                case "3" -> bookingMenu.viewAll();

                case "4" -> bookingMenu.update();

                case "5" -> bookingMenu.cancelForAdmin();

                case "0" -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * F. Manage Classrooms
     */
    protected void manageClassrooms() {
        boolean running = true;

        while (running) {
            System.out.println("\n========== MANAGE CLASSROOMS ==========");

            System.out.println("1. Create classroom");
            System.out.println("2. View a classroom");
            System.out.println("3. View all classrooms");
            System.out.println("4. Update classroom");
            System.out.println("5. Delete classroom");
            System.out.println("0. Back");

            System.out.print("Choice: ");

            switch (scanner.nextLine()) {
                case "1" -> classroomMenu.create();

                case "2" -> classroomMenu.viewOne();

                case "3" -> classroomMenu.viewAll();

                case "4" -> classroomMenu.update();

                case "5" -> classroomMenu.delete();

                case "0" -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
