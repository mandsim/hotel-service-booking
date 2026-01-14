package com.hotelbooking.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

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
        room.setAvailability(new ArrayList<>());
    }

    /**
     * Тест проверки доступности номера - один период, даты в пределах диапазона
     */
    @Test
    void testIsAvailable_SinglePeriod_WithinRange() {
        Availability availability = new Availability();
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(10));
        availability.setIsAvailable(true);
        room.getAvailability().add(availability);

        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        boolean result = room.isAvailable(startDate, endDate);

        assertTrue(result);
    }

    /**
     * Тест проверки доступности номера - один период, точное совпадение дат
     */
    @Test
    void testIsAvailable_SinglePeriod_ExactMatch() {
        Availability availability = new Availability();
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(10));
        availability.setIsAvailable(true);
        room.getAvailability().add(availability);

        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(10);

        boolean result = room.isAvailable(startDate, endDate);

        assertTrue(result);
    }

    /**
     * Тест проверки доступности номера - один период, даты вне диапазона
     */
    @Test
    void testIsAvailable_SinglePeriod_OutsideRange() {
        Availability availability = new Availability();
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(10));
        availability.setIsAvailable(true);
        room.getAvailability().add(availability);

        LocalDate startDate = LocalDate.now().plusDays(20);
        LocalDate endDate = LocalDate.now().plusDays(25);

        boolean result = room.isAvailable(startDate, endDate);

        assertFalse(result);
    }

    /**
     * Тест проверки доступности номера - несколько смежных периодов
     */
    @Test
    void testIsAvailable_MultiplePeriods_Adjacent() {
        Availability availability1 = new Availability();
        availability1.setStartDate(LocalDate.now().plusDays(1));
        availability1.setEndDate(LocalDate.now().plusDays(5));
        availability1.setIsAvailable(true);

        Availability availability2 = new Availability();
        availability2.setStartDate(LocalDate.now().plusDays(6));
        availability2.setEndDate(LocalDate.now().plusDays(10));
        availability2.setIsAvailable(true);

        room.getAvailability().add(availability1);
        room.getAvailability().add(availability2);

        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(8);

        boolean result = room.isAvailable(startDate, endDate);

        assertTrue(result); // Должно быть доступно, так как периоды смежные
    }

    /**
     * Тест проверки доступности номера - несколько периодов с пробелом
     */
    @Test
    void testIsAvailable_MultiplePeriods_WithGap() {
        Availability availability1 = new Availability();
        availability1.setStartDate(LocalDate.now().plusDays(1));
        availability1.setEndDate(LocalDate.now().plusDays(5));
        availability1.setIsAvailable(true);

        Availability availability2 = new Availability();
        availability2.setStartDate(LocalDate.now().plusDays(10));
        availability2.setEndDate(LocalDate.now().plusDays(15));
        availability2.setIsAvailable(true);

        room.getAvailability().add(availability1);
        room.getAvailability().add(availability2);

        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(12); // Пересекает оба периода с пробелом

        boolean result = room.isAvailable(startDate, endDate);

        assertFalse(result); // Не должно быть доступно из-за пробела
    }

    /**
     * Тест проверки доступности номера с невалидными датами
     */
    @Test
    void testIsAvailable_InvalidDates() {
        LocalDate startDate = LocalDate.now().plusDays(5);
        LocalDate endDate = LocalDate.now().plusDays(2); // endDate раньше startDate

        boolean result = room.isAvailable(startDate, endDate);

        assertFalse(result);
    }

    /**
     * Тест проверки доступности номера с null датами
     */
    @Test
    void testIsAvailable_NullDates() {
        assertFalse(room.isAvailable(null, LocalDate.now()));
        assertFalse(room.isAvailable(LocalDate.now(), null));
        assertFalse(room.isAvailable(null, null));
    }

    /**
     * Тест проверки доступности номера - период помечен как недоступный
     */
    @Test
    void testIsAvailable_NotAvailablePeriod() {
        Availability availability = new Availability();
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(10));
        availability.setIsAvailable(false); // Период недоступен
        room.getAvailability().add(availability);

        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        boolean result = room.isAvailable(startDate, endDate);

        assertFalse(result);
    }
}
