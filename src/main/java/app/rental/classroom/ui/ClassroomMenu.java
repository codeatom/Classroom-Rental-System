package app.rental.classroom.ui;

import app.rental.classroom.model.*;
import app.rental.classroom.service.ClassroomService;

import java.util.*;
import java.util.stream.Collectors;

public class ClassroomMenu {

    private final Scanner scanner;
    private final ClassroomService classroomService;

    public ClassroomMenu(Scanner scanner, ClassroomService classroomService) {
        this.scanner = scanner;
        this.classroomService = classroomService;
    }

    public void viewAll() {
        classroomService.findAll().forEach(System.out::println);
    }

    public void viewOne() {
        System.out.print("Classroom ID: ");
        long id = Long.parseLong(scanner.nextLine());
        System.out.println(classroomService.findById(id));
    }

    public void create() {
        System.out.println("\n--- CREATE CLASSROOM ---");

        System.out.print("Name: ");
        String name = scanner.nextLine();

        System.out.print("Capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Equipment (comma-separated, or blank): ");
        Set<Equipment> equipment = readEquipment();

        System.out.print("Accessible (true/false): ");
        boolean isAccessible = Boolean.parseBoolean(scanner.nextLine());

        Classroom room = new Classroom(
                0, name, capacity, equipment, isAccessible, true);

        classroomService.create(room);
        System.out.println("Classroom created. ID: " + room.getId());
    }

    public void update() {
        viewAll();

        System.out.print("Classroom ID: ");
        long id = Long.parseLong(scanner.nextLine());

        Classroom room = classroomService.findById(id);

        System.out.print("New name (" + room.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isBlank()) room.setName(name);

        System.out.print("New capacity (" + room.getCapacity() + "): ");
        String capacity = scanner.nextLine();
        if (!capacity.isBlank()) {
            room.setCapacity(Integer.parseInt(capacity));
        }

        System.out.print("New equipment (blank to keep): ");
        String equipment = scanner.nextLine();
        if (!equipment.isBlank()) {
            room.setEquipment(Arrays.stream(equipment.split(","))
                    .map(String::trim)
                    .map(String::toUpperCase)
                    .map(Equipment::valueOf)
                    .collect(Collectors.toSet()));
        }

        System.out.print("Accessible true/false (blank to keep): ");
        String isAccessible = scanner.nextLine();
        if (!isAccessible.isBlank()) {
            room.setAccessible(Boolean.parseBoolean(isAccessible));
        }

        classroomService.update(room);
        System.out.println("Classroom updated.");
    }

    public void delete() {
        viewAll();

        System.out.print("Classroom ID to delete: ");
        long id = Long.parseLong(scanner.nextLine());

        classroomService.delete(id);
        System.out.println("Classroom deleted.");
    }

    public void search() {
        System.out.print("Required capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Required equipment (comma-separated, blank for none): ");
        Set<Equipment> equipment = readEquipment();

        System.out.print("Require accessibility? (true/false): ");
        boolean isAccessible = Boolean.parseBoolean(scanner.nextLine());

        var results = classroomService.search(
                capacity, new ArrayList<>(equipment), isAccessible);

        if (results.isEmpty()) {
            System.out.println("No matching classrooms found.");
        } else {
            results.forEach(System.out::println);
        }
    }

    private Set<Equipment> readEquipment() {
        String value = scanner.nextLine().trim();

        if (value.isEmpty()) return Set.of();

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(Equipment::valueOf)
                .collect(Collectors.toSet());
    }
}