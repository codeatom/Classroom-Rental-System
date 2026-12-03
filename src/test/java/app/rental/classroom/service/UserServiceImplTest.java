package app.rental.classroom.service;

import app.rental.classroom.exception.UserNotFoundException;
import app.rental.classroom.model.User;
import app.rental.classroom.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void findByIdShouldReturnUser() {
        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.findById(1L);

        assertSame(user, result);
        verify(userRepository).findById(1L);
    }

    @Test
    void findByIdShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.findById(1L)
        );
    }

    @Test
    void findAllShouldReturnUsers() {
        List<User> users = List.of(
                mock(User.class),
                mock(User.class)
        );

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.findAll();

        assertEquals(2, result.size());
        assertSame(users, result);
        verify(userRepository).findAll();
    }

    @Test
    void findAllShouldReturnEmptyListWhenNoUsersExist() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<User> result = userService.findAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void updateShouldUpdateExistingUser() {
        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.update(user);

        verify(userRepository).findById(1L);
        verify(userRepository).update(user);
    }

    @Test
    void updateShouldNotUpdateWhenUserDoesNotExist() {
        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.update(user)
        );

        verify(userRepository, never()).update(any());
    }

    @Test
    void deactivateShouldSetActiveToFalse() {
        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.deactivate(1L);

        verify(user).setActive(false);
        verify(userRepository).update(user);
    }

    @Test
    void deactivateShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.deactivate(1L)
        );

        verify(userRepository, never()).update(any());
    }
}
