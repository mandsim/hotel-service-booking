package com.hotelbooking.model;

/**
 * Роли пользователей в системе
 */
public enum UserRole {
    CUSTOMER("Клиент"),
    OWNER("Владелец"),
    ADMIN("Администратор");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}