package com.hotelbooking.service;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    /**
     * Настройка перед каждым тестом
     */
    @BeforeEach
    void setUp() {
        lenient().when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "encoded_" + invocation.getArgument(0));
    }

    /**
     * Тест успешной регистрации клиента
     */
    @Test
    void testRegisterCustomer_Success() {
        String name = "Тестовый клиент";
        String email = "customer@test.com";
        String password = "password123";
        String phone = "+79991234567";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId(1L);
            return customer;
        });

        Customer result = authService.registerCustomer(name, email, password, phone);

        assertNotNull(result);
        assertEquals(1, result.getId().intValue());
        assertEquals(name, result.getName());
        assertEquals(email, result.getEmail());
        assertEquals("encoded_password123", result.getPassword());
        assertEquals(UserRole.CUSTOMER, result.getRole());
        assertEquals(phone, result.getPhone());

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(customerRepository).save(any(Customer.class));
    }

    /**
     * Тест регистрации клиента с существующим email
     */
    @Test
    void testRegisterCustomer_EmailExists() {
        String email = "existing@test.com";
        Customer existingCustomer = new Customer();
        existingCustomer.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingCustomer));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authService.registerCustomer("Новый клиент", email, "password", "+79991234567");
        });

        assertEquals("Пользователь с таким email уже существует", exception.getMessage());
        verify(customerRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    /**
     * Тест успешной регистрации владельца
     */
    @Test
    void testRegisterOwner_Success() {
        String name = "Тестовый владелец";
        String email = "owner@test.com";
        String password = "password123";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> {
            Owner owner = invocation.getArgument(0);
            owner.setId(1L);
            return owner;
        });

        Owner result = authService.registerOwner(name, email, password);

        assertNotNull(result);
        assertEquals(1, result.getId().intValue());
        assertEquals(name, result.getName());
        assertEquals(email, result.getEmail());
        assertEquals("encoded_password123", result.getPassword());
        assertEquals(UserRole.OWNER, result.getRole());

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(ownerRepository).save(any(Owner.class));
    }

    /**
     * Тест регистрации владельца с существующим email
     */
    @Test
    void testRegisterOwner_EmailExists() {
        String email = "existing@test.com";
        Owner existingOwner = new Owner();
        existingOwner.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingOwner));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authService.registerOwner("Новый владелец", email, "password");
        });

        assertEquals("Пользователь с таким email уже существует", exception.getMessage());
        verify(ownerRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    /**
     * Тест успешной регистрации администратора
     */
    @Test
    void testRegisterAdmin_Success() {
        String name = "Тестовый админ";
        String email = "admin@test.com";
        String password = "password123";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> {
            Admin admin = invocation.getArgument(0);
            admin.setId(1L);
            return admin;
        });

        Admin result = authService.registerAdmin(name, email, password);

        assertNotNull(result);
        assertEquals(1, result.getId().intValue());
        assertEquals(name, result.getName());
        assertEquals(email, result.getEmail());
        assertEquals("encoded_password123", result.getPassword());
        assertEquals(UserRole.ADMIN, result.getRole());

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(adminRepository).save(any(Admin.class));
    }

    /**
     * Тест регистрации администратора с существующим email
     */
    @Test
    void testRegisterAdmin_EmailExists() {
        String email = "existing@test.com";
        Admin existingAdmin = new Admin();
        existingAdmin.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingAdmin));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authService.registerAdmin("Новый админ", email, "password");
        });

        assertEquals("Пользователь с таким email уже существует", exception.getMessage());
        verify(adminRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    /**
     * Тест успешного получения текущего пользователя
     */
    @Test
    void testGetCurrentUser_Success() {
        String email = "user@test.com";
        Customer user = new Customer();
        user.setId(1L);
        user.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        User result = authService.getCurrentUser(email);

        assertNotNull(result);
        assertEquals(user, result);
        verify(userRepository).findByEmail(email);
        verifyNoMoreInteractions(userRepository);
    }

    /**
     * Тест получения несуществующего пользователя
     */
    @Test
    void testGetCurrentUser_NotFound() {
        String email = "notfound@test.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authService.getCurrentUser(email);
        });

        assertEquals("Пользователь не найден", exception.getMessage());
        verify(userRepository).findByEmail(email);
        verifyNoMoreInteractions(userRepository);
    }
}
