package com.hotelbooking.service;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private Customer customer;
    private Owner owner;
    private Admin admin;

    /**
     * Настройка тестовых данных перед каждым тестом
     */
    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("Тестовый клиент");
        customer.setEmail("customer@test.com");
        customer.setRole(UserRole.CUSTOMER);

        owner = new Owner();
        owner.setId(2L);
        owner.setName("Тестовый владелец");
        owner.setEmail("owner@test.com");
        owner.setRole(UserRole.OWNER);

        admin = new Admin();
        admin.setId(3L);
        admin.setName("Тестовый админ");
        admin.setEmail("admin@test.com");
        admin.setRole(UserRole.ADMIN);
    }

    /**
     * Тест получения всех пользователей
     */
    @Test
    void testGetAllUsers() {
        List<User> users = new ArrayList<>();
        users.add(customer);
        users.add(owner);
        users.add(admin);

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(3, result.size());
        assertTrue(result.contains(customer));
        assertTrue(result.contains(owner));
        assertTrue(result.contains(admin));
        verify(userRepository).findAll();
    }

    /**
     * Тест получения всех пользователей - пустой список
     */
    @Test
    void testGetAllUsers_Empty() {
        when(userRepository.findAll()).thenReturn(new ArrayList<>());

        List<User> result = userService.getAllUsers();

        assertTrue(result.isEmpty());
        verify(userRepository).findAll();
    }

    /**
     * Тест получения количества пользователей
     */
    @Test
    void testGetUserCount() {
        when(userRepository.count()).thenReturn(5L);

        int result = (int) userService.getUserCount();

        assertEquals(5, result);
        verify(userRepository).count();
    }

    /**
     * Тест получения количества пользователей - ноль
     */
    @Test
    void testGetUserCount_Zero() {
        when(userRepository.count()).thenReturn(0L);

        int result = (int) userService.getUserCount();

        assertEquals(0, result);
        verify(userRepository).count();
    }

    /**
     * Тест успешного удаления пользователя
     */
    @Test
    void testDeleteUser_Success() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
        verifyNoMoreInteractions(userRepository);
    }

    /**
     * Тест удаления пользователя с разными ID
     */
    @Test
    void testDeleteUser_DifferentIds() {
        doNothing().when(userRepository).deleteById(anyLong());

        userService.deleteUser(1L);
        userService.deleteUser(2L);
        userService.deleteUser(3L);

        verify(userRepository, times(3)).deleteById(anyLong());
        verify(userRepository).deleteById(1L);
        verify(userRepository).deleteById(2L);
        verify(userRepository).deleteById(3L);
    }
}
