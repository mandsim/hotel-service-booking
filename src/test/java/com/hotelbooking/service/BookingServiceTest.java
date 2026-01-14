package com.hotelbooking.service;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AvailabilityRepository availabilityRepository;

    @InjectMocks
    private BookingService bookingService;

    private Customer customer;
    private Room room;
    private Property property;
    private City city;
    private Owner owner;
    private Availability availability;

    /**
     * Настройка тестовых данных перед каждым тестом
     */
    @BeforeEach
    void setUp() {
        // Создаем тестовые данные
        city = new City();
        city.setId(1L);
        city.setName("Москва");

        owner = new Owner();
        owner.setId(1L);
        owner.setName("Владелец");
        owner.setEmail("owner@test.com");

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

        customer = new Customer();
        customer.setId(1L);
        customer.setName("Тестовый клиент");
        customer.setEmail("customer@test.com");
        customer.setPhone("+79991234567");

        availability = new Availability();
        availability.setId(1L);
        availability.setRoom(room);
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(10));
        availability.setIsAvailable(true);

        room.getAvailability().add(availability);
    }

    /**
     * Тест успешного создания бронирования
     */
    @Test
    void testCreateBooking_Success() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        lenient().when(availabilityRepository.findAvailableByRoomId(1L)).thenReturn(List.of(availability));
        when(bookingRepository.existsConflictingBooking(1L, startDate, endDate)).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(1L);
            // Пересчитываем цену после сохранения
            booking.calculatePrice();
            return booking;
        });

        Booking result = bookingService.createBooking(1L, 1L, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.getId().intValue());
        assertEquals(customer, result.getCustomer());
        assertEquals(room, result.getRoom());
        assertEquals(startDate, result.getStartDate());
        assertEquals(endDate, result.getEndDate());
        assertEquals(BookingStatus.PENDING, result.getStatus());
        assertEquals(3000.0, result.getTotalPrice(), 0.01); // 3 ночи * 1000

        verify(customerRepository).findById(1L);
        verify(roomRepository).findById(1L);
        // availabilityRepository.findAvailableByRoomId вызывается только при ошибке доступности
        verify(bookingRepository).existsConflictingBooking(1L, startDate, endDate);
        verify(bookingRepository).save(any(Booking.class));
    }

    /**
     * Тест создания бронирования с невалидными датами
     */
    @Test
    void testCreateBooking_InvalidDates() {
        LocalDate startDate = LocalDate.now().plusDays(5);
        LocalDate endDate = LocalDate.now().plusDays(2);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(1L, 1L, startDate, endDate);
        });

        assertEquals("Дата окончания должна быть позже даты начала", exception.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    /**
     * Тест создания бронирования с несуществующим клиентом
     */
    @Test
    void testCreateBooking_CustomerNotFound() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(1L, 1L, startDate, endDate);
        });

        assertEquals("Клиент не найден: 1", exception.getMessage());
        verify(roomRepository, never()).findById(any());
    }

    /**
     * Тест создания бронирования с несуществующим номером
     */
    @Test
    void testCreateBooking_RoomNotFound() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(roomRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(1L, 1L, startDate, endDate);
        });

        assertEquals("Номер не найден: 1", exception.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    /**
     * Тест создания бронирования для недоступного номера
     */
    @Test
    void testCreateBooking_RoomNotAvailable() {
        LocalDate startDate = LocalDate.now().plusDays(20); // Вне доступного периода
        LocalDate endDate = LocalDate.now().plusDays(25);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(availabilityRepository.findAvailableByRoomId(1L)).thenReturn(List.of(availability));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(1L, 1L, startDate, endDate);
        });

        assertTrue(exception.getMessage().contains("Комната недоступна на выбранные даты"));
        verify(bookingRepository, never()).save(any());
    }

    /**
     * Тест создания бронирования с конфликтом дат
     */
    @Test
    void testCreateBooking_ConflictingBooking() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        lenient().when(availabilityRepository.findAvailableByRoomId(1L)).thenReturn(List.of(availability));
        when(bookingRepository.existsConflictingBooking(1L, startDate, endDate)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(1L, 1L, startDate, endDate);
        });

        assertEquals("Комната уже забронирована на выбранные даты", exception.getMessage());
        verify(bookingRepository, never()).save(any());
        verify(customerRepository).findById(1L);
        verify(roomRepository).findById(1L);
        verify(bookingRepository).existsConflictingBooking(1L, startDate, endDate);
    }

    /**
     * Тест успешной отмены бронирования
     */
    @Test
    void testCancelBooking_Success() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setCustomer(customer);
        booking.setRoom(room);
        booking.setStartDate(LocalDate.now().plusDays(2));
        booking.setEndDate(LocalDate.now().plusDays(5));
        booking.setStatus(BookingStatus.PENDING);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        Booking result = bookingService.cancelBooking(1L);

        assertEquals(BookingStatus.CANCELLED, result.getStatus());
        verify(bookingRepository).findById(1L);
        verify(bookingRepository).save(booking);
    }

    /**
     * Тест отмены несуществующего бронирования
     */
    @Test
    void testCancelBooking_NotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.cancelBooking(1L);
        });

        assertEquals("Бронирование не найдено: 1", exception.getMessage());
    }

    /**
     * Тест успешного обновления статуса бронирования
     */
    @Test
    void testUpdateBookingStatus_Success() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus(BookingStatus.PENDING);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        Booking result = bookingService.updateBookingStatus(1L, BookingStatus.CONFIRMED);

        assertEquals(BookingStatus.CONFIRMED, result.getStatus());
        verify(bookingRepository).findById(1L);
        verify(bookingRepository).save(booking);
    }

    /**
     * Тест проверки доступности номера - номер доступен
     */
    @Test
    void testCheckRoomAvailability_Available() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsConflictingBooking(1L, startDate, endDate)).thenReturn(false);

        boolean result = bookingService.checkRoomAvailability(1L, startDate, endDate);

        assertTrue(result);
    }

    /**
     * Тест проверки доступности номера - номер недоступен
     */
    @Test
    void testCheckRoomAvailability_NotAvailable() {
        LocalDate startDate = LocalDate.now().plusDays(20);
        LocalDate endDate = LocalDate.now().plusDays(25);

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        boolean result = bookingService.checkRoomAvailability(1L, startDate, endDate);

        assertFalse(result);
    }

    /**
     * Тест проверки доступности номера с невалидными датами
     */
    @Test
    void testCheckRoomAvailability_InvalidDates() {
        LocalDate startDate = LocalDate.now().plusDays(5);
        LocalDate endDate = LocalDate.now().plusDays(2);

        boolean result = bookingService.checkRoomAvailability(1L, startDate, endDate);

        assertFalse(result);
        verify(roomRepository, never()).findById(any());
    }

    /**
     * Тест получения количества бронирований
     */
    @Test
    void testGetBookingCount() {
        when(bookingRepository.count()).thenReturn(10L);

        int result = (int) bookingService.getBookingCount();

        assertEquals(10, result);
        verify(bookingRepository).count();
    }

    /**
     * Тест получения количества бронирований - ноль
     */
    @Test
    void testGetBookingCount_Zero() {
        when(bookingRepository.count()).thenReturn(0L);

        int result = (int) bookingService.getBookingCount();

        assertEquals(0, result);
        verify(bookingRepository).count();
    }

    /**
     * Тест получения всех бронирований с деталями
     */
    @Test
    void testGetAllBookingsWithDetails() {
        Booking booking1 = new Booking();
        booking1.setId(1L);
        booking1.setStatus(BookingStatus.PENDING);

        Booking booking2 = new Booking();
        booking2.setId(2L);
        booking2.setStatus(BookingStatus.CONFIRMED);

        List<Booking> bookings = List.of(booking1, booking2);
        when(bookingRepository.findAllWithDetails()).thenReturn(bookings);

        List<Booking> result = bookingService.getAllBookingsWithDetails();

        assertEquals(2, result.size());
        assertEquals(booking1, result.get(0));
        assertEquals(booking2, result.get(1));
        verify(bookingRepository).findAllWithDetails();
    }

    /**
     * Тест получения всех бронирований с деталями - пустой список
     */
    @Test
    void testGetAllBookingsWithDetails_Empty() {
        when(bookingRepository.findAllWithDetails()).thenReturn(new ArrayList<>());

        List<Booking> result = bookingService.getAllBookingsWithDetails();

        assertTrue(result.isEmpty());
        verify(bookingRepository).findAllWithDetails();
    }

    /**
     * Тест получения последних N бронирований
     */
    @Test
    void testGetRecentBookings() {
        Booking booking1 = new Booking();
        booking1.setId(1L);
        booking1.setStatus(BookingStatus.PENDING);

        Booking booking2 = new Booking();
        booking2.setId(2L);
        booking2.setStatus(BookingStatus.CONFIRMED);

        Booking booking3 = new Booking();
        booking3.setId(3L);
        booking3.setStatus(BookingStatus.REJECTED);

        List<Booking> allBookings = List.of(booking1, booking2, booking3);
        when(bookingRepository.findAllWithDetails()).thenReturn(allBookings);

        List<Booking> result = bookingService.getRecentBookings(2);

        assertEquals(2, result.size());
        assertEquals(booking1, result.get(0));
        assertEquals(booking2, result.get(1));
        verify(bookingRepository).findAllWithDetails();
    }

    /**
     * Тест получения последних N бронирований - лимит больше количества
     */
    @Test
    void testGetRecentBookings_LimitGreaterThanTotal() {
        Booking booking1 = new Booking();
        booking1.setId(1L);

        List<Booking> allBookings = List.of(booking1);
        when(bookingRepository.findAllWithDetails()).thenReturn(allBookings);

        List<Booking> result = bookingService.getRecentBookings(10);

        assertEquals(1, result.size());
        assertEquals(booking1, result.get(0));
        verify(bookingRepository).findAllWithDetails();
    }

    /**
     * Тест получения последних N бронирований - лимит равен нулю
     */
    @Test
    void testGetRecentBookings_ZeroLimit() {
        Booking booking1 = new Booking();
        booking1.setId(1L);

        List<Booking> allBookings = List.of(booking1);
        when(bookingRepository.findAllWithDetails()).thenReturn(allBookings);

        List<Booking> result = bookingService.getRecentBookings(0);

        assertTrue(result.isEmpty());
        verify(bookingRepository).findAllWithDetails();
    }
}
