package com.hotelbooking.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Администратор системы
 */
@Entity
@Table(name = "admins")
public class Admin extends User {

    public Admin() {
        super();
        this.role = UserRole.ADMIN;
    }

    public Admin(String name, String email, String password) {
        super(name, email, password, UserRole.ADMIN);
    }

}