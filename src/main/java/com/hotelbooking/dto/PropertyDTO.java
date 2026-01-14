package com.hotelbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO для недвижимости
 */
public class PropertyDTO {
    private Long id;

    @NotBlank(message = "Название обязательно")
    private String name;

    @NotNull(message = "Город обязателен")
    private Long cityId;

    private String cityName;

    @NotBlank(message = "Улица обязательна")
    private String street;

    @NotBlank(message = "Номер дома обязателен")
    private String number;

    private String description;

    @NotNull(message = "ID владельца обязателен")
    private Long ownerId;

    private String ownerName;

    public PropertyDTO() {
    }

    public PropertyDTO(Long id, String name, Long cityId, String cityName, String street, String number, String description, Long ownerId, String ownerName) {
        this.id = id;
        this.name = name;
        this.cityId = cityId;
        this.cityName = cityName;
        this.street = street;
        this.number = number;
        this.description = description;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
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

    public Long getCityId() {
        return cityId;
    }

    public void setCityId(Long cityId) {
        this.cityId = cityId;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    /**
     * Получить полный адрес в формате "г. city, ул. street, д. number"
     */
    public String getFullAddress() {
        if (cityName == null || street == null || number == null) {
            return "";
        }
        return String.format("г. %s, ул. %s, д. %s", cityName, street, number);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
}