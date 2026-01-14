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
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private PropertyService propertyService;

    private City city;
    private Owner owner;
    private Property property;
    private Room room;
    private Availability availability;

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
        owner.setEmail("owner@test.com");

        property = new Property();
        property.setId(1L);
        property.setName("Тестовый отель");
        property.setCity(city);
        property.setStreet("Тестовая");
        property.setNumber("1");
        property.setOwner(owner);
        property.setRooms(new ArrayList<>());

        room = new Room();
        room.setId(1L);
        room.setProperty(property);
        room.setRoomNumber("101");
        room.setCapacity(2);
        room.setPricePerNight(1000.0);
        room.setAvailability(new ArrayList<>());

        availability = new Availability();
        availability.setId(1L);
        availability.setRoom(room);
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(10));
        availability.setIsAvailable(true);

        room.getAvailability().add(availability);
        property.getRooms().add(room);
    }

    /**
     * Тест получения всех отелей
     */
    @Test
    void testGetAllProperties() {
        List<Property> properties = List.of(property);
        when(propertyRepository.findAll()).thenReturn(properties);

        List<Property> result = propertyService.getAllProperties();

        assertEquals(1, result.size());
        assertEquals(property, result.get(0));
        verify(propertyRepository).findAll();
    }

    /**
     * Тест успешного получения отеля по ID
     */
    @Test
    void testGetPropertyById_Success() {
        when(propertyRepository.findByIdWithOwner(1L)).thenReturn(Optional.of(property));

        Optional<Property> result = propertyService.getPropertyById(1L);

        assertTrue(result.isPresent());
        assertEquals(property, result.get());
        verify(propertyRepository).findByIdWithOwner(1L);
    }

    /**
     * Тест получения несуществующего отеля по ID
     */
    @Test
    void testGetPropertyById_NotFound() {
        when(propertyRepository.findByIdWithOwner(1L)).thenReturn(Optional.empty());

        Optional<Property> result = propertyService.getPropertyById(1L);

        assertTrue(result.isEmpty());
    }

    /**
     * Тест поиска отелей с фильтром по городу
     */
    @Test
    void testFindPropertiesWithFilters_ByCity() {
        List<Property> properties = List.of(property);
        when(propertyRepository.findByCityId(1L)).thenReturn(properties);

        List<Property> result = propertyService.findPropertiesWithFilters(1L, null, null, null);

        assertEquals(1, result.size());
        assertEquals(property, result.get(0));
        verify(propertyRepository).findByCityId(1L);
    }

    /**
     * Тест поиска отелей с фильтром по вместимости
     */
    @Test
    void testFindPropertiesWithFilters_ByCapacity() {
        List<Property> properties = List.of(property);
        when(propertyRepository.findAll()).thenReturn(properties);
        when(roomRepository.findByPropertyId(1L)).thenReturn(List.of(room));

        List<Property> result = propertyService.findPropertiesWithFilters(null, 2, null, null);

        assertEquals(1, result.size());
        verify(propertyRepository).findAll();
    }

    /**
     * Тест поиска отелей с фильтром по вместимости - нет совпадений
     */
    @Test
    void testFindPropertiesWithFilters_ByCapacity_NoMatch() {
        List<Property> properties = List.of(property);
        when(propertyRepository.findAll()).thenReturn(properties);
        when(roomRepository.findByPropertyId(1L)).thenReturn(List.of(room));

        List<Property> result = propertyService.findPropertiesWithFilters(null, 5, null, null);

        assertEquals(0, result.size());
    }

    /**
     * Тест поиска отелей с фильтром по датам
     */
    @Test
    void testFindPropertiesWithFilters_ByDates() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = LocalDate.now().plusDays(5);

        List<Property> properties = List.of(property);
        when(propertyRepository.findAll()).thenReturn(properties);
        when(roomRepository.findByPropertyId(1L)).thenReturn(List.of(room));

        List<Property> result = propertyService.findPropertiesWithFilters(null, null, startDate, endDate);

        assertEquals(1, result.size());
        verify(propertyRepository).findAll();
    }

    /**
     * Тест поиска отелей с фильтрами по городу и вместимости
     */
    @Test
    void testFindPropertiesWithFilters_ByCityAndCapacity() {
        List<Property> properties = List.of(property);
        when(propertyRepository.findByCityId(1L)).thenReturn(properties);
        when(roomRepository.findByPropertyId(1L)).thenReturn(List.of(room));

        List<Property> result = propertyService.findPropertiesWithFilters(1L, 2, null, null);

        assertEquals(1, result.size());
        verify(propertyRepository).findByCityId(1L);
    }

    /**
     * Тест успешного удаления отеля
     */
    @Test
    void testDeleteProperty_Success() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(bookingRepository.findByPropertyId(1L)).thenReturn(new ArrayList<>());

        propertyService.deleteProperty(1L);

        verify(propertyRepository).findById(1L);
        verify(bookingRepository).findByPropertyId(1L);
        verify(propertyRepository).deleteById(1L);
    }

    /**
     * Тест удаления несуществующего отеля
     */
    @Test
    void testDeleteProperty_NotFound() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            propertyService.deleteProperty(1L);
        });

        assertEquals("Недвижимость не найдена", exception.getMessage());
        verify(propertyRepository, never()).deleteById(any());
    }

    /**
     * Тест удаления отеля с активными бронированиями
     */
    @Test
    void testDeleteProperty_WithActiveBookings() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(bookingRepository.findByPropertyId(1L)).thenReturn(List.of(booking));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            propertyService.deleteProperty(1L);
        });

        assertTrue(exception.getMessage().contains("активных бронирований"));
        verify(propertyRepository, never()).deleteById(any());
    }

    /**
     * Тест получения свободных периодов без бронирований
     */
    @Test
    void testGetFreePeriods_NoBookings() {
        when(availabilityRepository.findAvailableByRoomId(1L)).thenReturn(List.of(availability));
        when(bookingRepository.findActiveBookingsByRoomId(1L)).thenReturn(new ArrayList<>());

        List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> result = 
            propertyService.getFreePeriods(1L);

        assertEquals(1, result.size());
        assertEquals(availability.getStartDate(), result.get(0).getKey());
        assertEquals(availability.getEndDate(), result.get(0).getValue());
    }

    /**
     * Тест получения свободных периодов с существующими бронированиями
     */
    @Test
    void testGetFreePeriods_WithBookings() {
        Booking booking = new Booking();
        booking.setStartDate(LocalDate.now().plusDays(3));
        booking.setEndDate(LocalDate.now().plusDays(5));
        booking.setStatus(BookingStatus.CONFIRMED);

        when(availabilityRepository.findAvailableByRoomId(1L)).thenReturn(List.of(availability));
        when(bookingRepository.findActiveBookingsByRoomId(1L)).thenReturn(List.of(booking));

        List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> result = 
            propertyService.getFreePeriods(1L);

        assertFalse(result.isEmpty());
        // Должен быть период до бронирования и после
    }

    /**
     * Тест проверки конфликта доступности - конфликта нет
     */
    @Test
    void testHasAvailabilityConflict_NoConflict() {
        LocalDate newStart = LocalDate.now().plusDays(20);
        LocalDate newEnd = LocalDate.now().plusDays(25);

        when(availabilityRepository.findByRoomId(1L)).thenReturn(List.of(availability));

        boolean result = propertyService.hasAvailabilityConflict(1L, newStart, newEnd, null);

        assertFalse(result);
    }

    /**
     * Тест проверки конфликта доступности - есть конфликт
     */
    @Test
    void testHasAvailabilityConflict_WithConflict() {
        LocalDate newStart = LocalDate.now().plusDays(2);
        LocalDate newEnd = LocalDate.now().plusDays(5);

        when(availabilityRepository.findByRoomId(1L)).thenReturn(List.of(availability));

        boolean result = propertyService.hasAvailabilityConflict(1L, newStart, newEnd, null);

        assertTrue(result);
    }

    /**
     * Тест проверки конфликта доступности с исключением периода
     */
    @Test
    void testHasAvailabilityConflict_ExcludeAvailability() {
        LocalDate newStart = LocalDate.now().plusDays(2);
        LocalDate newEnd = LocalDate.now().plusDays(5);

        when(availabilityRepository.findByRoomId(1L)).thenReturn(List.of(availability));

        boolean result = propertyService.hasAvailabilityConflict(1L, newStart, newEnd, 1L);

        assertFalse(result); // Конфликта нет, так как исключили текущий период
    }
}
