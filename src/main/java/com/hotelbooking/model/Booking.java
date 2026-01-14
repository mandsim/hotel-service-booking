package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Бронирование
 */
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Клиент обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull(message = "Номер обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @NotNull(message = "Дата начала обязательна")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Дата окончания обязательна")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Общая стоимость обязательна")
    @Column(name = "total_price", nullable = false)
    private Double totalPrice = 0.0;

    @NotNull(message = "Статус обязателен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    public Booking() {
        this.status = BookingStatus.PENDING;
    }

    public Booking(Customer customer, Room room, LocalDate startDate, LocalDate endDate) {
        this.customer = customer;
        this.room = room;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = BookingStatus.PENDING;
        calculatePrice();
    }

    /**
     * Рассчитать стоимость бронирования
     */
    public void calculatePrice() {
        if (startDate != null && endDate != null && room != null && room.getPricePerNight() != null) {
            long nights = ChronoUnit.DAYS.between(startDate, endDate);
            this.totalPrice = nights * room.getPricePerNight();
        }
    }

    /**
     * Отменить бронирование
     */
    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    // Helper methods для получения ID
    public Long getCustomerId() {
        return customer != null ? customer.getId() : null;
    }

    public Long getRoomId() {
        return room != null ? room.getId() : null;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", customerId=" + getCustomerId() +
                ", roomId=" + getRoomId() +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", totalPrice=" + totalPrice +
                ", status=" + status +
                '}';
    }
}
