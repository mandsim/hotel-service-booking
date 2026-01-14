package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Номер
 */
@Entity
@Table(name = "rooms", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"property_id", "room_number"})
})
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Недвижимость обязательна")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @NotBlank(message = "Номер комнаты обязателен")
    @Column(name = "room_number", nullable = false, length = 20)
    private String roomNumber;

    @Min(value = 1, message = "Вместимость должна быть положительной")
    @Column(nullable = true) // Временно nullable для миграции старых данных
    private Integer capacity;

    @NotNull(message = "Цена за ночь обязательна")
    @Min(value = 0, message = "Цена должна быть положительной")
    @Column(name = "price_per_night", nullable = false)
    private Double pricePerNight;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Availability> availability = new ArrayList<>();

    public Room() {
    }

    public Room(Property property, String roomNumber, Integer capacity, Double pricePerNight) {
        this.property = property;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
    }

    public Room(Property property, String roomNumber, Integer capacity, Double pricePerNight, String description) {
        this.property = property;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.description = description;
    }

    /**
     * Проверить доступность номера на указанные даты
     */
    public boolean isAvailable(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return false;
        }
        
        List<Availability> relevantAvailabilities = availability.stream()
                .filter(av -> av.getIsAvailable() != null && av.getIsAvailable())
                .filter(av -> {
                    return !av.getStartDate().isAfter(endDate) && !av.getEndDate().isBefore(startDate);
                })
                .sorted((a, b) -> {
                    int startCompare = a.getStartDate().compareTo(b.getStartDate());
                    if (startCompare != 0) {
                        return startCompare;
                    }
                    return a.getEndDate().compareTo(b.getEndDate());
                })
                .collect(java.util.stream.Collectors.toList());
        
        if (relevantAvailabilities.isEmpty()) {
            return false;
        }
        
        LocalDate mergedStart = null;
        LocalDate mergedEnd = null;
        
        for (Availability av : relevantAvailabilities) {
            if (mergedStart == null) {
                mergedStart = av.getStartDate();
                mergedEnd = av.getEndDate();
            } else {
                if (!av.getStartDate().isAfter(mergedEnd.plusDays(1))) {
                    if (av.getEndDate().isAfter(mergedEnd)) {
                        mergedEnd = av.getEndDate();
                    }
                } else {
                    if (!mergedStart.isAfter(startDate) && !mergedEnd.isBefore(endDate)) {
                        return true;
                    }
                    mergedStart = av.getStartDate();
                    mergedEnd = av.getEndDate();
                }
            }
            
            if (!mergedStart.isAfter(startDate) && !mergedEnd.isBefore(endDate)) {
                return true;
            }
        }
        return mergedStart != null && 
               !mergedStart.isAfter(startDate) && 
               !mergedEnd.isBefore(endDate);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    // Helper method для получения propertyId
    public Long getPropertyId() {
        return property != null ? property.getId() : null;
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

    public List<Availability> getAvailability() {
        return availability;
    }

    public void setAvailability(List<Availability> availability) {
        this.availability = availability;
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", roomNumber='" + roomNumber + '\'' +
                ", capacity=" + capacity +
                ", pricePerNight=" + pricePerNight +
                ", description='" + description + '\'' +
                '}';
    }
}
