package app.rental.classroom;

import app.rental.classroom.database.DatabaseInitializer;
import app.rental.classroom.repository.*;
import app.rental.classroom.service.*;
import app.rental.classroom.ui.*;

import java.util.Scanner;

/**
 * Application entry point.
 *
 * Initializes the MySQL database, creates repositories and services,
 * constructs the menus and starts the console application.
 */
public class Main {

    public static void main(String[] args) {

        try {

            // Initialize the database and default super administrator.
            new DatabaseInitializer().initialize();

            System.out.println("Database initialized successfully.");

            Scanner scanner = new Scanner(System.in);

            // Repositories.
            UserRepository userRepository =
                    new UserRepositoryImpl();

            CustomerRepository customerRepository =
                    new CustomerRepositoryImpl();

            ClassroomRepository classroomRepository =
                    new ClassroomRepositoryImpl();

            BookingRepository bookingRepository =
                    new BookingRepositoryImpl();

            // Services.
            UserService userService =
                    new UserServiceImpl(userRepository);

            ClassroomService classroomService =
                    new ClassroomServiceImpl(classroomRepository);

            CustomerService customerService =
                    new CustomerServiceImpl(
                            customerRepository, userRepository);

            BookingService bookingService =
                    new BookingServiceImpl(
                            bookingRepository,
                            classroomService,
                            customerService);

            AuthenticationService authenticationService =
                    new AuthenticationServiceImpl(userRepository);

            // Menus.
            ClassroomMenu classroomMenu =
                    new ClassroomMenu(scanner, classroomService);

            CustomerMenu customerMenu =
                    new CustomerMenu(scanner, customerService);

            BookingMenu bookingMenu =
                    new BookingMenu(
                            scanner,
                            bookingService,
                            classroomService,
                            customerService);

            AdminMenu adminMenu =
                    new AdminMenu(
                            scanner,
                            classroomMenu,
                            customerMenu,
                            bookingMenu);

            SuperAdminMenu superAdminMenu =
                    new SuperAdminMenu(
                            scanner,
                            classroomMenu,
                            customerMenu,
                            bookingMenu,
                            authenticationService);

            CustomerDashboard customerDashboard =
                    new CustomerDashboard(
                            scanner,
                            classroomMenu,
                            customerMenu,
                            bookingMenu,
                            customerService);

            customerDashboard.setBookingService(bookingService);

            ConsoleMenu consoleMenu =
                    new ConsoleMenu(
                            scanner,
                            classroomMenu,
                            customerMenu,
                            bookingMenu,
                            authenticationService,
                            customerService,
                            customerDashboard,
                            adminMenu,
                            superAdminMenu,
                            bookingService);

            // Start the application.
            consoleMenu.start();

        } catch (Exception e) {
            System.err.println("APPLICATION STARTUP FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}