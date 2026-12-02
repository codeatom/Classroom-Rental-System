package app.rental.classroom.repository;

import app.rental.classroom.model.Classroom;
import java.util.List;
import java.util.Optional;

public interface ClassroomRepository {
    Classroom save(Classroom classroom);
    Optional<Classroom> findById(long id);
    List<Classroom> findAll();
    void update(Classroom classroom);
    void delete(long id);
}