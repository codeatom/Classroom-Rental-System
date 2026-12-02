package app.rental.classroom.service;

import app.rental.classroom.model.Classroom;
import app.rental.classroom.model.Equipment;
import java.util.List;

public interface ClassroomService {
    Classroom create(Classroom classroom);
    Classroom findById(long id);
    List<Classroom> findAll();
    List<Classroom> search(int capacity, List<Equipment> equipment,
                           boolean requireAccessible);
    void update(Classroom classroom);
    void delete(long id);
}