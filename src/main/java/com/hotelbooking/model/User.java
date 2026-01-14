package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Базовый класс пользователя
 */
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email")
})
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_id_seq", allocationSize = 1)
    protected Long id;

    @NotBlank(message = "Имя обязательно")
    @Column(nullable = false, length = 100)
    protected String name;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Email должен быть корректным")
    @Column(nullable = false, unique = true, length = 100)
    protected String email;

    @NotBlank(message = "Пароль обязателен")
    @Column(nullable = false, length = 255)
    protected String password;

    @NotNull(message = "Роль обязательна")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    protected UserRole role;

    public User() {
    }

    public User(String name, String email, String password, UserRole role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }


    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                '}';
    }
}
