package com.hotelbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO для номера
 */
public class RoomDTO {
    private Long id;
    private Long propertyId;

    @NotBlank(message = "Номер комнаты обязателен")
    private String roomNumber;

    @NotNull(message = "Вместимость обязательна")
    @Min(value = 1, message = "Вместимость должна быть положительной")
    private Integer capacity;

    @NotNull(message = "Цена за ночь обязательна")
    @Min(value = 0, message = "Цена должна быть положительной")
    private Double pricePerNight;

    private String description;

    public RoomDTO() {
    }

    public RoomDTO(Long id, Long propertyId, String roomNumber, Integer capacity, Double pricePerNight) {
        this.id = id;
        this.propertyId = propertyId;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
    }

    public RoomDTO(Long id, Long propertyId, String roomNumber, Integer capacity, Double pricePerNight, String description) {
        this.id = id;
        this.propertyId = propertyId;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.description = description;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(Double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
