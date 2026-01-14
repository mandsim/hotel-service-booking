package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Клиент системы
 */
@Entity
@Table(name = "customers")
public class Customer extends User {

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Неверный формат телефона")
    @Column(length = 20)
    private String phone;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    public Customer() {
        super();
        this.role = UserRole.CUSTOMER;
    }

    public Customer(String name, String email, String password, String phone) {
        super(name, email, password, UserRole.CUSTOMER);
        this.phone = phone;
    }

    /**
     * Создать бронирование
     */
    public Booking makeBooking(Room room, LocalDate startDate, LocalDate endDate) {
        Booking booking = new Booking();
        booking.setCustomer(this);
        booking.setRoom(room);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setStatus(BookingStatus.PENDING);
        booking.calculatePrice();
        this.bookings.add(booking);
        return booking;
    }

    // Getters and Setters
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }
}