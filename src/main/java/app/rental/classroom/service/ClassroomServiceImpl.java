package app.rental.classroom.service;

import app.rental.classroom.exception.ClassroomNotFoundException;
import app.rental.classroom.model.*;
import app.rental.classroom.repository.ClassroomRepository;

import java.util.List;
import java.util.Set;

public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomRepository repository;

    public ClassroomServiceImpl(ClassroomRepository repository) {
        this.repository = repository;
    }

    @Override
    public Classroom create(Classroom classroom) {
        validate(classroom);
        classroom.setActive(true);
        return repository.save(classroom);
    }

    @Override
    public Classroom findById(long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ClassroomNotFoundException(
                                "Classroom not found."));
    }

    @Override
    public List<Classroom> findAll() {
        return repository.findAll().stream()
                .filter(Classroom::isActive)
                .sorted(java.util.Comparator.comparing(
                        Classroom::getName))
                .toList();
    }

    @Override
    public List<Classroom> search(int capacity,
                                  List<Equipment> equipment,
                                  boolean requireAccessible) {

        Set<Equipment> required = Set.copyOf(equipment);

        return findAll().stream()
                .filter(room -> room.getCapacity() >= capacity)
                .filter(room -> room.getEquipment().containsAll(required))
                .filter(room -> !requireAccessible ||
                        room.isAccessible())
                .sorted(java.util.Comparator
                        .comparingInt(Classroom::getCapacity)
                        .thenComparing(Classroom::getName))
                .toList();
    }

    @Override
    public void update(Classroom classroom) {
        findById(classroom.getId());
        validate(classroom);
        repository.update(classroom);
    }

    @Override
    public void delete(long id) {
        findById(id);
        repository.delete(id);
    }

    private void validate(Classroom room) {
        if (room.getName() == null || room.getName().isBlank()) {
            throw new IllegalArgumentException("Room name is required.");
        }

        if (room.getCapacity() <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero.");
        }

        if (room.getEquipment() == null) {
            room.setEquipment(Set.of());
        }
    }
}