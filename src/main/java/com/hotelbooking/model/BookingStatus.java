package com.hotelbooking.model;

/**
 * Статус бронирования
 */
public enum BookingStatus {
    PENDING("Ожидает подтверждения"),
    CONFIRMED("Подтверждено"),
    REJECTED("Отклонено"),
    CANCELLED("Отменено");

    private final String description;

    BookingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
