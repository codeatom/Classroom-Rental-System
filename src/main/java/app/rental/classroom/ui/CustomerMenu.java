package app.rental.classroom.ui;

import app.rental.classroom.model.*;
import app.rental.classroom.service.CustomerService;

import java.util.Scanner;

/**
 * Provides customer registration and customer administration.
 */
public class CustomerMenu {

    private final Scanner scanner;
    private final CustomerService customerService;

    public CustomerMenu(Scanner scanner, CustomerService customerService) {
        this.scanner = scanner;
        this.customerService = customerService;
    }

    public void viewAll() {
        customerService.findAll().forEach(System.out::println);
    }

    public void viewOne() {
        System.out.print("Customer ID: ");
        long id = Long.parseLong(scanner.nextLine());

        System.out.println(customerService.findById(id));
    }

    /**
     * Registers a new company or individual account.
     */
    public void register() {
        System.out.println("\n--- CUSTOMER REGISTRATION ---");
        System.out.println("1. Company");
        System.out.println("2. Individual");

        String type = scanner.nextLine();

        if (!type.equals("1") && !type.equals("2")) {
            System.out.println("Invalid customer type.");
            return;
        }

        System.out.print("Name: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        System.out.print("Address: ");
        String address = scanner.nextLine();

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        Customer customer = type.equals("1")
                ? new Company(0, 0, name, email, phone, address)
                : new Individual(0, 0, name, email, phone, address);

        customerService.register(customer, username, password);

        System.out.println("Account created successfully.");
    }

    /**
     * Allows an administrator to register a customer.
     */
    public void createOnBehalf() {
        register();
    }

    public void update() {
        viewAll();

        System.out.print("Customer ID: ");
        long id = Long.parseLong(scanner.nextLine());

        Customer customer = customerService.findById(id);

        editCustomer(customer);

        customerService.update(customer);

        System.out.println("Customer updated.");
    }

    public void updateOwnProfile(long userId) {
        Customer customer = customerService.findByUserId(userId);

        editCustomer(customer);

        customerService.update(customer);

        System.out.println("Your information has been updated.");
    }

    public void updateOwnAccount(long userId) {
        System.out.print("New username: ");
        String username = scanner.nextLine();

        System.out.print("New password: ");
        String password = scanner.nextLine();

        customerService.updateAccount(userId, username, password);

        System.out.println("Account credentials updated.");
    }

    private void editCustomer(Customer customer) {
        System.out.print("Name (" + customer.getName() + "): ");
        String name = scanner.nextLine();

        if (!name.isBlank()) {
            customer.setName(name);
        }

        System.out.print("Email (" + customer.getEmail() + "): ");
        String email = scanner.nextLine();

        if (!email.isBlank()) {
            customer.setEmail(email);
        }

        System.out.print("Phone (" + customer.getPhone() + "): ");
        String phone = scanner.nextLine();

        if (!phone.isBlank()) {
            customer.setPhone(phone);
        }

        System.out.print("Address (" + customer.getAddress() + "): ");
        String address = scanner.nextLine();

        if (!address.isBlank()) {
            customer.setAddress(address);
        }
    }

    public void delete() {
        viewAll();

        System.out.print("Customer ID: ");
        long id = Long.parseLong(scanner.nextLine());

        System.out.print("Confirm deletion? (yes/no): ");

        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            customerService.delete(id);
            System.out.println("Customer deleted.");
        }
    }

    public void deleteOwnAccount(long userId) {
        Customer customer = customerService.findByUserId(userId);

        System.out.print(
                "This permanently deletes your account and cancels "
                        + "your active bookings. Continue? (yes/no): ");

        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            customerService.delete(customer.getId());
            System.out.println("Your account has been deleted.");
        }
    }


    /**
     * Allows a customer to update both their profile
     * information and login credentials.
     */
    public void updateOwnDetails(long userId) {
        System.out.println("\n--- UPDATE CUSTOMER INFORMATION ---");

        // Update personal/customer information.
        Customer customer = customerService.findByUserId(userId);

        editCustomer(customer);

        customerService.update(customer);

        System.out.println("Customer information updated.");

        // Update login credentials.
        System.out.println("\n--- UPDATE ACCOUNT CREDENTIALS ---");

        System.out.print("New username: ");
        String username = scanner.nextLine();

        System.out.print("New password: ");
        String password = scanner.nextLine();

        customerService.updateAccount(userId, username, password);

        System.out.println("Account credentials updated successfully.");
    }

}