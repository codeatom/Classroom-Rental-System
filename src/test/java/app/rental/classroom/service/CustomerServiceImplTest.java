package app.rental.classroom.service;

import app.rental.classroom.exception.CustomerNotFoundException;
import app.rental.classroom.model.Customer;
import app.rental.classroom.model.User;
import app.rental.classroom.repository.CustomerRepository;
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
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void findByIdShouldReturnCustomer() {
        Customer customer = mock(Customer.class);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.findById(1L);

        assertSame(customer, result);
        verify(customerRepository).findById(1L);
    }

    @Test
    void findByIdShouldThrowWhenCustomerDoesNotExist() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.findById(1L)
        );
    }

    @Test
    void findByUserIdShouldReturnCustomer() {
        Customer customer = mock(Customer.class);

        when(customerRepository.findByUserId(10L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.findByUserId(10L);

        assertSame(customer, result);
        verify(customerRepository).findByUserId(10L);
    }

    @Test
    void findByUserIdShouldThrowWhenCustomerDoesNotExist() {
        when(customerRepository.findByUserId(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.findByUserId(10L)
        );
    }

    @Test
    void findAllShouldReturnCustomers() {
        List<Customer> customers = List.of(
                mock(Customer.class),
                mock(Customer.class)
        );

        when(customerRepository.findAll()).thenReturn(customers);

        List<Customer> result = customerService.findAll();

        assertEquals(2, result.size());
        assertSame(customers, result);
    }

    @Test
    void updateShouldDelegateToRepository() {
        Customer customer = mock(Customer.class);

        customerService.update(customer);

        verify(customerRepository).update(customer);
    }

    @Test
    void updateAccountShouldUpdateUsernameAndPassword() {
        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.findByUsername("newUser"))
                .thenReturn(Optional.empty());

        customerService.updateAccount(
                1L, "newUser", "password123"
        );

        verify(user).setUsername("newUser");
        verify(user).setPasswordHash(anyString());
        verify(userRepository).update(user);
    }

    @Test
    void updateAccountShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateAccount(
                        1L, "newUser", "password123"
                )
        );

        verify(userRepository, never()).update(any());
    }

    @Test
    void updateAccountShouldRejectUsernameUsedByAnotherUser() {
        User user = mock(User.class);
        User existingUser = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.findByUsername("existing"))
                .thenReturn(Optional.of(existingUser));

        when(existingUser.getId()).thenReturn(2L);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateAccount(
                        1L, "existing", "password123"
                )
        );

        verify(userRepository, never()).update(any());
    }

    @Test
    void updateAccountShouldAllowExistingUsernameForSameUser() {
        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.findByUsername("sameUser"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(1L);

        customerService.updateAccount(
                1L, "sameUser", "password123"
        );

        verify(userRepository).update(user);
    }

    @Test
    void updateAccountShouldRejectShortPassword() {
        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateAccount(
                        1L, "newUser", "short"
                )
        );

        verify(userRepository, never()).update(any());
    }

    @Test
    void updateAccountShouldRejectNullPassword() {
        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateAccount(
                        1L, "newUser", null
                )
        );

        verify(userRepository, never()).update(any());
    }


    @Test
    void registerShouldRejectDuplicateUsername() {
        when(userRepository.findByUsername("existing"))
                .thenReturn(Optional.of(mock(User.class)));

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.register(
                        mock(Customer.class),
                        "existing",
                        "password123"
                )
        );
    }

    @Test
    void registerShouldRejectShortPassword() {
        when(userRepository.findByUsername("newUser"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.register(
                        mock(Customer.class),
                        "newUser",
                        "short"
                )
        );
    }

    @Test
    void registerShouldRejectInvalidEmail() {
        when(userRepository.findByUsername("newUser"))
                .thenReturn(Optional.empty());

        Customer customer = mock(Customer.class);

        when(customer.getEmail()).thenReturn("invalid-email");

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.register(
                        customer,
                        "newUser",
                        "password123"
                )
        );
    }

}
