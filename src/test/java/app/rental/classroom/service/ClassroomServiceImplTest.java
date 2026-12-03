package app.rental.classroom.service;

import app.rental.classroom.exception.ClassroomNotFoundException;
import app.rental.classroom.model.Classroom;
import app.rental.classroom.model.Equipment;
import app.rental.classroom.repository.ClassroomRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassroomServiceImplTest {

    @Mock
    private ClassroomRepository classroomRepository;

    @InjectMocks
    private ClassroomServiceImpl classroomService;

    private Classroom classroom;

    @BeforeEach
    void setUp() {
        classroom = new Classroom(
                1,
                "Room A",
                30,
                Set.of(Equipment.PROJECTOR),
                true,
                true
        );
    }

    @Test
    void createClassroomSuccessfully() {
        when(classroomRepository.save(classroom))
                .thenReturn(classroom);

        Classroom result = classroomService.create(classroom);

        assertNotNull(result);
        assertTrue(result.isActive());

        verify(classroomRepository).save(classroom);
    }

    @Test
    void createClassroomWithBlankNameThrowsException() {
        classroom.setName(" ");

        assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.create(classroom)
        );

        verify(classroomRepository, never()).save(any());
    }

    @Test
    void createClassroomWithNullNameThrowsException() {
        classroom.setName(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.create(classroom)
        );
    }

    @Test
    void createClassroomWithZeroCapacityThrowsException() {
        classroom.setCapacity(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.create(classroom)
        );
    }

    @Test
    void createClassroomWithNegativeCapacityThrowsException() {
        classroom.setCapacity(-5);

        assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.create(classroom)
        );
    }

    @Test
    void createClassroomWithNullEquipmentUsesEmptySet() {
        classroom.setEquipment(null);

        when(classroomRepository.save(classroom))
                .thenReturn(classroom);

        classroomService.create(classroom);

        assertNotNull(classroom.getEquipment());
        assertTrue(classroom.getEquipment().isEmpty());
    }

    @Test
    void findClassroomSuccessfully() {
        when(classroomRepository.findById(1))
                .thenReturn(Optional.of(classroom));

        Classroom result = classroomService.findById(1);

        assertEquals("Room A", result.getName());
    }

    @Test
    void findMissingClassroomThrowsException() {
        when(classroomRepository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                ClassroomNotFoundException.class,
                () -> classroomService.findById(999)
        );
    }

    @Test
    void findAllReturnsOnlyActiveClassrooms() {
        Classroom inactive = new Classroom(
                2, "Room B", 20, Set.of(), false, false
        );

        when(classroomRepository.findAll())
                .thenReturn(List.of(inactive, classroom));

        List<Classroom> result = classroomService.findAll();

        assertEquals(1, result.size());
        assertEquals("Room A", result.get(0).getName());
    }

    @Test
    void searchReturnsClassroomsMatchingCapacity() {
        Classroom small = new Classroom(
                1, "Small", 10, Set.of(), false, true
        );

        Classroom large = new Classroom(
                2, "Large", 50, Set.of(), false, true
        );

        when(classroomRepository.findAll())
                .thenReturn(List.of(small, large));

        List<Classroom> result = classroomService.search(
                20, List.of(), false
        );

        assertEquals(1, result.size());
        assertEquals("Large", result.get(0).getName());
    }

    @Test
    void searchChecksRequiredEquipment() {
        Classroom projectorRoom = new Classroom(
                1, "Projector Room", 30,
                Set.of(Equipment.PROJECTOR), false, true
        );

        Classroom emptyRoom = new Classroom(
                2, "Empty Room", 30,
                Set.of(), false, true
        );

        when(classroomRepository.findAll())
                .thenReturn(List.of(projectorRoom, emptyRoom));

        List<Classroom> result = classroomService.search(
                10, List.of(Equipment.PROJECTOR), false
        );

        assertEquals(1, result.size());
        assertEquals("Projector Room", result.get(0).getName());
    }

    @Test
    void searchChecksAccessibility() {
        Classroom accessible = new Classroom(
                1, "Accessible", 30, Set.of(), true, true
        );

        Classroom inaccessible = new Classroom(
                2, "Inaccessible", 30, Set.of(), false, true
        );

        when(classroomRepository.findAll())
                .thenReturn(List.of(accessible, inaccessible));

        List<Classroom> result = classroomService.search(
                10, List.of(), true
        );

        assertEquals(1, result.size());
        assertTrue(result.get(0).isAccessible());
    }

    @Test
    void searchSortsByCapacity() {
        Classroom large = new Classroom(
                1, "Large", 50, Set.of(), false, true
        );

        Classroom small = new Classroom(
                2, "Small", 20, Set.of(), false, true
        );

        when(classroomRepository.findAll())
                .thenReturn(List.of(large, small));

        List<Classroom> result = classroomService.search(
                10, List.of(), false
        );

        assertEquals("Small", result.get(0).getName());
        assertEquals("Large", result.get(1).getName());
    }

    @Test
    void updateClassroomSuccessfully() {
        when(classroomRepository.findById(1))
                .thenReturn(Optional.of(classroom));

        classroomService.update(classroom);

        verify(classroomRepository).update(classroom);
    }

    @Test
    void updateMissingClassroomThrowsException() {
        when(classroomRepository.findById(999))
                .thenReturn(Optional.empty());

        classroom.setId(999);

        assertThrows(
                ClassroomNotFoundException.class,
                () -> classroomService.update(classroom)
        );

        verify(classroomRepository, never()).update(any());
    }

    @Test
    void deleteClassroomSuccessfully() {
        when(classroomRepository.findById(1))
                .thenReturn(Optional.of(classroom));

        classroomService.delete(1);

        verify(classroomRepository).delete(1);
    }

    @Test
    void deleteMissingClassroomThrowsException() {
        when(classroomRepository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                ClassroomNotFoundException.class,
                () -> classroomService.delete(999)
        );

        verify(classroomRepository, never()).delete(anyLong());
    }
}
