package com.hotelbooking.service;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис аутентификации и регистрации
 */
@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final OwnerRepository ownerRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserRepository userRepository,
                      CustomerRepository customerRepository,
                      OwnerRepository ownerRepository,
                      AdminRepository adminRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.ownerRepository = ownerRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Регистрация нового клиента
     */
    public Customer registerCustomer(String name, String email, String password, String phone) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setPassword(passwordEncoder.encode(password));
        customer.setRole(UserRole.CUSTOMER);
        customer.setPhone(phone);

        return customerRepository.save(customer);
    }

    /**
     * Регистрация нового владельца отеля
     */
    public Owner registerOwner(String name, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        Owner owner = new Owner();
        owner.setName(name);
        owner.setEmail(email);
        owner.setPassword(passwordEncoder.encode(password));
        owner.setRole(UserRole.OWNER);

        return ownerRepository.save(owner);
    }

    /**
     * Регистрация администратора (только для существующих админов)
     */
    public Admin registerAdmin(String name, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        Admin admin = new Admin();
        admin.setName(name);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(UserRole.ADMIN);

        return adminRepository.save(admin);
    }

    /**
     * Получить текущего пользователя
     */
    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    /**
     * Получить владельца по email
     */
    public Owner getOwnerByEmail(String email) {
        return ownerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Владелец не найден"));
    }

    /**
     * Регистрация пользователя по роли
     */
    public User registerUser(String name, String email, String password, String phone, String role) {
        if ("CUSTOMER".equals(role)) {
            return registerCustomer(name, email, password, phone);
        } else if ("OWNER".equals(role)) {
            return registerOwner(name, email, password);
        } else {
            throw new IllegalArgumentException("Неверная роль: " + role);
        }
    }
}