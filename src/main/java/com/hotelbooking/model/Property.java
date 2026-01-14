package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Недвижимость
 */
@Entity
@Table(name = "properties")
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название обязательно")
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull(message = "Город обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @NotBlank(message = "Улица обязательна")
    @Column(nullable = false, length = 200)
    private String street;

    @NotBlank(message = "Номер дома обязателен")
    @Column(nullable = false, length = 20)
    private String number;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Владелец обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Room> rooms = new ArrayList<>();

    public Property() {
    }

    public Property(String name, City city, String street, String number, String description, Owner owner) {
        this.name = name;
        this.city = city;
        this.street = street;
        this.number = number;
        this.description = description;
        this.owner = owner;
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

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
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
        if (city == null || street == null || number == null) {
            return "";
        }
        try {
            return String.format("г. %s, ул. %s, д. %s", city.getName(), street, number);
        } catch (Exception e) {
            return "";
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    @Override
    public String toString() {
        return "Property{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", city=" + (city != null ? city.getName() : "null") +
                ", street='" + street + '\'' +
                ", number='" + number + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}