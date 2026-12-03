package app.rental.classroom.service;

import app.rental.classroom.exception.AuthenticationException;
import app.rental.classroom.model.User;
import app.rental.classroom.model.UserRole;
import app.rental.classroom.repository.UserRepository;
import app.rental.classroom.util.PasswordUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                1,
                "testadmin",
                PasswordUtil.hash("password123"),
                UserRole.ADMIN,
                true
        );
    }

    @Test
    void loginSuccessfully() {
        when(userRepository.findByUsername("testadmin"))
                .thenReturn(Optional.of(user));

        User result = authenticationService.login(
                "testadmin", "password123"
        );

        assertNotNull(result);
        assertEquals("testadmin", result.getUsername());
        assertEquals(UserRole.ADMIN, result.getRole());
    }

    @Test
    void loginWithUnknownUsernameThrowsException() {
        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        "unknown", "password123"
                )
        );
    }

    @Test
    void loginWithWrongPasswordThrowsException() {
        when(userRepository.findByUsername("testadmin"))
                .thenReturn(Optional.of(user));

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        "testadmin", "wrongpassword"
                )
        );
    }

    @Test
    void inactiveUserCannotLogin() {
        user.setActive(false);

        when(userRepository.findByUsername("testadmin"))
                .thenReturn(Optional.of(user));

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        "testadmin", "password123"
                )
        );
    }

    @Test
    void registerAdminSuccessfully() {
        when(userRepository.findByUsername("newadmin"))
                .thenReturn(Optional.empty());

        authenticationService.registerAdmin(
                "newadmin", "password123"
        );

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("newadmin", savedUser.getUsername());
        assertEquals(UserRole.ADMIN, savedUser.getRole());
        assertTrue(savedUser.isActive());

        assertNotEquals("password123", savedUser.getPasswordHash());
        assertTrue(PasswordUtil.verify(
                "password123", savedUser.getPasswordHash()
        ));
    }

    @Test
    void registerAdminWithExistingUsernameThrowsException() {
        when(userRepository.findByUsername("testadmin"))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerAdmin(
                        "testadmin", "password123"
                )
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void registerAdminWithShortPasswordThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerAdmin(
                        "newadmin", "short"
                )
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void registerAdminWithNullPasswordThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerAdmin(
                        "newadmin", null
                )
        );

        verify(userRepository, never()).save(any());
    }
}
