package com.hotelbooking.model;

/**
 * Тип номера в отеле
 */
public enum RoomType {
    SINGLE("Одноместный"),
    DOUBLE("Двухместный"),
    SUITE("Люкс"),
    FAMILY("Семейный");

    private final String description;

    RoomType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
