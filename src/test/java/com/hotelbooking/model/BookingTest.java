package com.hotelbooking.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest {

    private Customer customer;
    private Room room;
    private Property property;
    private City city;
    private Owner owner;

    /**
     * Настройка тестовых данных перед каждым тестом
     */
    @BeforeEach
    void setUp() {
        city = new City();
        city.setId(1L);
        city.setName("Москва");

        owner = new Owner();
        owner.setId(1L);
        owner.setName("Владелец");

        property = new Property();
        property.setId(1L);
        property.setName("Тестовый отель");
        property.setCity(city);
        property.setStreet("Тестовая");
        property.setNumber("1");
        property.setOwner(owner);

        room = new Room();
        room.setId(1L);
        room.setProperty(property);
        room.setRoomNumber("101");
        room.setCapacity(2);
        room.setPricePerNight(1000.0);

        customer = new Customer();
        customer.setId(1L);
        customer.setName("Тестовый клиент");
        customer.setEmail("customer@test.com");
    }

    /**
     * Тест расчета цены бронирования - одна ночь
     */
    @Test
    void testCalculatePrice_SingleNight() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(2); // 1 ночь

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);

        booking.calculatePrice();

        assertEquals(1000.0, booking.getTotalPrice());
    }

    /**
     * Тест расчета цены бронирования - несколько ночей
     */
    @Test
    void testCalculatePrice_MultipleNights() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(6); // 5 ночей

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);

        booking.calculatePrice();

        assertEquals(5000.0, booking.getTotalPrice());
    }

    /**
     * Тест расчета цены при создании бронирования через конструктор
     */
    @Test
    void testCalculatePrice_Constructor() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(4); // 3 ночи

        Booking booking = new Booking(customer, room, startDate, endDate);

        assertEquals(3000.0, booking.getTotalPrice());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals(customer, booking.getCustomer());
        assertEquals(room, booking.getRoom());
    }

    /**
     * Тест расчета цены бронирования с другой ценой за ночь
     */
    @Test
    void testCalculatePrice_WithDifferentPrice() {
        room.setPricePerNight(2500.0);
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(4); // 3 ночи

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);

        booking.calculatePrice();

        assertEquals(7500.0, booking.getTotalPrice());
    }

    /**
     * Тест расчета цены бронирования с null значениями
     */
    @Test
    void testCalculatePrice_NullValues() {
        Booking booking = new Booking();
        booking.setTotalPrice(1000.0);
        // Не устанавливаем room, startDate, endDate

        booking.calculatePrice();

        // Если room или даты null, цена не пересчитывается, остается прежней
        assertEquals(1000.0, booking.getTotalPrice());
    }

    /**
     * Тест отмены бронирования
     */
    @Test
    void testCancel() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);

        booking.cancel();

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    /**
     * Тест получения ID клиента
     */
    @Test
    void testGetCustomerId() {
        Booking booking = new Booking();
        booking.setCustomer(customer);

        Long result = booking.getCustomerId();

        assertEquals(1, result.intValue());
    }

    /**
     * Тест получения ID клиента - клиент null
     */
    @Test
    void testGetCustomerId_Null() {
        Booking booking = new Booking();
        booking.setCustomer(null);

        Long result = booking.getCustomerId();

        assertNull(result);
    }

    /**
     * Тест получения ID номера
     */
    @Test
    void testGetRoomId() {
        Booking booking = new Booking();
        booking.setRoom(room);

        Long result = booking.getRoomId();

        assertEquals(1, result.intValue());
    }

    /**
     * Тест получения ID номера - номер null
     */
    @Test
    void testGetRoomId_Null() {
        Booking booking = new Booking();
        booking.setRoom(null);

        Long result = booking.getRoomId();

        assertNull(result);
    }

    /**
     * Тест статуса по умолчанию при создании бронирования
     */
    @Test
    void testDefaultStatus() {
        Booking booking = new Booking();

        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }
}
