package com.hotelbooking.service;

import com.hotelbooking.model.Availability;
import com.hotelbooking.model.Booking;
import com.hotelbooking.model.City;
import com.hotelbooking.model.Property;
import com.hotelbooking.model.Room;
import com.hotelbooking.repository.AvailabilityRepository;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.CityRepository;
import com.hotelbooking.repository.PropertyRepository;
import com.hotelbooking.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для работы с недвижимостью
 */
@Service
@Transactional
public class PropertyService {
    
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final AvailabilityRepository availabilityRepository;
    private final BookingRepository bookingRepository;
    private final CityRepository cityRepository;

    @Autowired
    public PropertyService(PropertyRepository propertyRepository, 
                          RoomRepository roomRepository,
                          AvailabilityRepository availabilityRepository,
                          BookingRepository bookingRepository,
                          CityRepository cityRepository) {
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.availabilityRepository = availabilityRepository;
        this.bookingRepository = bookingRepository;
        this.cityRepository = cityRepository;
    }

    public List<Property> getAllProperties() {
        return propertyRepository.findAll();
    }

    public Optional<Property> getPropertyById(Long id) {
        return propertyRepository.findByIdWithOwner(id);
    }

    /**
     * @deprecated Используйте findPropertiesWithFilters с cityId вместо этого метода
     */
    @Deprecated
    public List<Property> findPropertiesByAddress(String address) {
        return propertyRepository.findByAddressContainingIgnoreCase(address);
    }

    /**
     * Найти отели с фильтрами по дате, вместимости и городу
     * @param cityId ID города (опционально)
     * @param capacity минимальная вместимость (опционально)
     * @param startDate дата заезда для проверки доступности (опционально)
     * @param endDate дата выезда для проверки доступности (опционально)
     * @return список отелей, соответствующих критериям
     */
    public List<Property> findPropertiesWithFilters(Long cityId, Integer capacity, LocalDate startDate, LocalDate endDate) {
        List<Property> properties;
        
        if (cityId != null) {
            properties = propertyRepository.findByCityId(cityId);
        } else {
            properties = propertyRepository.findAll();
        }
        
        if (startDate != null && endDate != null && capacity != null) {
            return properties.stream()
                    .filter(property -> hasAvailableRooms(property, capacity, startDate, endDate))
                    .collect(java.util.stream.Collectors.toList());
        } else if (startDate != null && endDate != null) {
            return properties.stream()
                    .filter(property -> hasAvailableRooms(property, 1, startDate, endDate))
                    .collect(java.util.stream.Collectors.toList());
        } else if (capacity != null) {
            return properties.stream()
                    .filter(property -> hasRoomsWithCapacity(property, capacity))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        return properties;
    }

    /**
     * Проверить, есть ли в отеле доступные номера с указанной вместимостью на указанные даты
     */
    private boolean hasAvailableRooms(Property property, Integer capacity, LocalDate startDate, LocalDate endDate) {
        List<Room> rooms = roomRepository.findByPropertyId(property.getId());
        return rooms.stream()
                .anyMatch(room -> 
                    room.getCapacity() != null && 
                    room.getCapacity() >= capacity && 
                    room.isAvailable(startDate, endDate)
                );
    }

    /**
     * Проверить, есть ли в отеле номера с указанной вместимостью
     */
    private boolean hasRoomsWithCapacity(Property property, Integer capacity) {
        List<Room> rooms = roomRepository.findByPropertyId(property.getId());
        return rooms.stream()
                .anyMatch(room -> 
                    room.getCapacity() != null && 
                    room.getCapacity() >= capacity
                );
    }

    public List<Room> getAllRooms(Long propertyId) {
        return roomRepository.findByPropertyId(propertyId);
    }

    public List<Room> getRoomsByCapacity(Long propertyId, Integer minCapacity) {
        return roomRepository.findByPropertyIdAndCapacityGreaterThanEqual(propertyId, minCapacity);
    }

    public Property saveProperty(Property property) {
        return propertyRepository.save(property);
    }

    public Room saveRoom(Room room) {
        return roomRepository.save(room);
    }

    /**
     * Сохранить комнату с периодом доступности
     */
    public Room saveRoomWithAvailability(Room room, LocalDate startDate, LocalDate endDate) {
        Room savedRoom = roomRepository.save(room);
        
        if (startDate != null && endDate != null) {
            Availability availability = new Availability(savedRoom, startDate, endDate, true);
            availabilityRepository.save(availability);
        }
        
        return savedRoom;
    }

    public Optional<Room> getRoomById(Long id) {
        return roomRepository.findById(id);
    }

    /**
     * Удалить недвижимость
     * Проверяет наличие активных бронирований перед удалением
     * @param id ID недвижимости
     * @throws IllegalArgumentException если есть активные бронирования
     */
    public void deleteProperty(Long id) {
        Optional<Property> propertyOpt = propertyRepository.findById(id);
        if (propertyOpt.isEmpty()) {
            throw new IllegalArgumentException("Недвижимость не найдена");
        }
        
        // Проверяем наличие активных бронирований
        List<Booking> activeBookings = bookingRepository.findByPropertyId(id).stream()
                .filter(booking -> booking.getStatus() != com.hotelbooking.model.BookingStatus.CANCELLED 
                        && booking.getStatus() != com.hotelbooking.model.BookingStatus.REJECTED)
                .collect(java.util.stream.Collectors.toList());
        
        if (!activeBookings.isEmpty()) {
            throw new IllegalArgumentException(
                String.format("Невозможно удалить недвижимость: есть %d активных бронирований. " +
                             "Сначала отмените или завершите все бронирования.", activeBookings.size()));
        }
        
        propertyRepository.deleteById(id);
    }

    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
    }

    /**
     * Получить доступные периоды для номера
     */
    public List<Availability> getAvailablePeriods(Long roomId) {
        return availabilityRepository.findAvailableByRoomId(roomId);
    }

    /**
     * Удалить период доступности
     */
    public void deleteAvailability(Long availabilityId) {
        availabilityRepository.deleteById(availabilityId);
    }

    /**
     * Получить период доступности по ID
     */
    public Optional<Availability> getAvailabilityById(Long availabilityId) {
        return availabilityRepository.findById(availabilityId);
    }

    /**
     * Проверить, конфликтует ли новый период доступности с существующими
     * @param roomId ID номера
     * @param newStartDate дата начала нового периода
     * @param newEndDate дата окончания нового периода
     * @param excludeAvailabilityId ID периода доступности, который нужно исключить из проверки (при редактировании)
     * @return true, если есть конфликт
     */
    public boolean hasAvailabilityConflict(Long roomId, LocalDate newStartDate, LocalDate newEndDate, Long excludeAvailabilityId) {
        // Получаем все существующие периоды доступности для номера
        List<Availability> existingAvailabilities = availabilityRepository.findByRoomId(roomId);
        
        for (Availability existing : existingAvailabilities) {
            if (existing.getId().equals(excludeAvailabilityId)) {
                continue;
            }
            
            LocalDate existingStart = existing.getStartDate();
            LocalDate existingEnd = existing.getEndDate();
            
            if (!newStartDate.isAfter(existingEnd) && !newEndDate.isBefore(existingStart)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Вычислить свободные периоды для номера (доступность минус бронирования)
     * @param roomId ID номера
     * @return список свободных периодов в виде пар (startDate, endDate)
     */
    public List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> getFreePeriods(Long roomId) {
        List<Availability> availabilities = availabilityRepository.findAvailableByRoomId(roomId);
        if (availabilities.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        List<com.hotelbooking.model.Booking> activeBookings = bookingRepository.findActiveBookingsByRoomId(roomId);
        
        List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> freePeriods = new java.util.ArrayList<>();
        
        for (Availability availability : availabilities) {
            LocalDate availStart = availability.getStartDate();
            LocalDate availEnd = availability.getEndDate();
            
            List<Booking> overlappingBookings = activeBookings.stream()
                    .filter(booking -> {
                        return !booking.getStartDate().isAfter(availEnd) && 
                               !booking.getEndDate().isBefore(availStart);
                    })
                    .sorted((a, b) -> a.getStartDate().compareTo(b.getStartDate()))
                    .collect(java.util.stream.Collectors.toList());
            
            if (overlappingBookings.isEmpty()) {
                freePeriods.add(new java.util.AbstractMap.SimpleEntry<>(availStart, availEnd));
            } else {
                LocalDate currentStart = availStart;
                
                for (Booking booking : overlappingBookings) {
                    LocalDate bookingStart = booking.getStartDate();
                    LocalDate bookingEnd = booking.getEndDate();
                    
                    if (currentStart.isBefore(bookingStart)) {
                        freePeriods.add(new java.util.AbstractMap.SimpleEntry<>(
                            currentStart, 
                            bookingStart.minusDays(1)));
                    }
                    
                    if (bookingEnd.isAfter(currentStart)) {
                        currentStart = bookingEnd.plusDays(1);
                    }
                }
                
                if (!currentStart.isAfter(availEnd)) {
                    freePeriods.add(new java.util.AbstractMap.SimpleEntry<>(currentStart, availEnd));
                }
            }
        }
        
        return mergeAdjacentPeriods(freePeriods);
    }
    
    /**
     * Объединить смежные периоды дат
     */
    private List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> mergeAdjacentPeriods(
            List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> periods) {
        if (periods.isEmpty()) {
            return periods;
        }
        
        periods.sort((a, b) -> a.getKey().compareTo(b.getKey()));
        
        List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> merged = new java.util.ArrayList<>();
        LocalDate currentStart = periods.get(0).getKey();
        LocalDate currentEnd = periods.get(0).getValue();
        
        for (int i = 1; i < periods.size(); i++) {
            LocalDate nextStart = periods.get(i).getKey();
            LocalDate nextEnd = periods.get(i).getValue();
            
            if (!nextStart.isAfter(currentEnd.plusDays(1))) {
                if (nextEnd.isAfter(currentEnd)) {
                    currentEnd = nextEnd;
                }
            } else {
                merged.add(new java.util.AbstractMap.SimpleEntry<>(currentStart, currentEnd));
                currentStart = nextStart;
                currentEnd = nextEnd;
            }
        }
        
        merged.add(new java.util.AbstractMap.SimpleEntry<>(currentStart, currentEnd));
        
        return merged;
    }

    /**
     * Сохранить период доступности
     */
    public void saveAvailability(Availability availability) {
        availabilityRepository.save(availability);
    }

    /**
     * Получить все города, отсортированные по имени
     */
    public List<City> getAllCities() {
        return cityRepository.findAllOrderByName();
    }

    /**
     * Получить город по ID
     */
    public Optional<City> getCityById(Long id) {
        return cityRepository.findById(id);
    }

    /**
     * Получить все отели владельца
     */
    public List<Property> getPropertiesByOwnerId(Long ownerId) {
        return propertyRepository.findByOwnerId(ownerId);
    }

    /**
     * Получить количество отелей
     */
    public long getPropertyCount() {
        return propertyRepository.count();
    }

    /**
     * Проверить, существует ли комната с таким номером в отеле
     */
    public boolean roomExists(Long propertyId, String roomNumber) {
        return roomRepository.existsByPropertyIdAndRoomNumber(propertyId, roomNumber);
    }

    /**
     * Получить количество бронирований для отеля
     */
    public long getBookingCountForProperty(Long propertyId) {
        return bookingRepository.findByRoomPropertyId(propertyId).size();
    }

    /**
     * Получить данные для формы бронирования (номер, отель, свободные периоды)
     */
    public BookingFormData getBookingFormData(Long roomId) {
        Optional<Room> roomOpt = getRoomById(roomId);
        if (roomOpt.isEmpty()) {
            throw new IllegalArgumentException("Номер не найден");
        }
        
        Room room = roomOpt.get();
        Long propertyId = room.getPropertyId();
        if (propertyId == null) {
            throw new IllegalArgumentException("Номер не привязан к отелю");
        }
        
        Optional<Property> propertyOpt = getPropertyById(propertyId);
        if (propertyOpt.isEmpty()) {
            throw new IllegalArgumentException("Отель не найден");
        }
        
        List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> freePeriods = getFreePeriods(roomId);
        
        return new BookingFormData(room, propertyOpt.get(), freePeriods);
    }
    
    /**
     * DTO для данных формы бронирования
     */
    public static class BookingFormData {
        private final Room room;
        private final Property property;
        private final List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> freePeriods;
        
        public BookingFormData(Room room, Property property, List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> freePeriods) {
            this.room = room;
            this.property = property;
            this.freePeriods = freePeriods;
        }
        
        public Room getRoom() { return room; }
        public Property getProperty() { return property; }
        public List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> getFreePeriods() { return freePeriods; }
    }

    /**
     * Получить отсортированные номера отеля по номеру комнаты
     */
    public List<Room> getRoomsSortedByNumber(Long propertyId) {
        List<Room> rooms = getAllRooms(propertyId);
        rooms.sort((r1, r2) -> {
            String num1 = r1.getRoomNumber() != null ? r1.getRoomNumber() : "";
            String num2 = r2.getRoomNumber() != null ? r2.getRoomNumber() : "";
            try {
                Integer n1 = Integer.parseInt(num1);
                Integer n2 = Integer.parseInt(num2);
                return n1.compareTo(n2);
            } catch (NumberFormatException e) {
                return num1.compareTo(num2);
            }
        });
        return rooms;
    }

    /**
     * Получить свободные периоды для всех номеров отеля
     */
    public java.util.Map<Long, List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>>> getFreePeriodsForAllRooms(Long propertyId) {
        List<Room> rooms = getAllRooms(propertyId);
        java.util.Map<Long, List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>>> roomFreePeriods = new java.util.HashMap<>();
        for (Room room : rooms) {
            List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>> freePeriods = getFreePeriods(room.getId());
            roomFreePeriods.put(room.getId(), freePeriods);
        }
        return roomFreePeriods;
    }

    /**
     * Проверить, что владелец имеет право на доступ к отелю
     */
    public void checkOwnerAccess(Long propertyId, Long ownerId) {
        Property property = getPropertyById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
        
        if (!property.getOwner().getId().equals(ownerId)) {
            throw new IllegalArgumentException("У вас нет прав на доступ к этому отелю");
        }
    }

    /**
     * Создать отель с проверкой прав
     */
    public void createPropertyForOwner(Property property, Long ownerId, Long cityId) {
        City city = getCityById(cityId)
                .orElseThrow(() -> new IllegalArgumentException("Город не найден"));
        
        property.setCity(city);
        saveProperty(property);
    }

    /**
     * Обновить отель с проверкой прав
     */
    public void updatePropertyForOwner(Long propertyId, Property updatedProperty, Long ownerId, Long cityId) {
        Property existingProperty = getPropertyById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
        
        checkOwnerAccess(propertyId, ownerId);
        
        City city = getCityById(cityId)
                .orElseThrow(() -> new IllegalArgumentException("Город не найден"));
        
        existingProperty.setName(updatedProperty.getName());
        existingProperty.setCity(city);
        existingProperty.setStreet(updatedProperty.getStreet());
        existingProperty.setNumber(updatedProperty.getNumber());
        existingProperty.setDescription(updatedProperty.getDescription());

        saveProperty(existingProperty);
    }

    /**
     * Удалить отель с проверкой прав владельца
     */
    public void deletePropertyForOwner(Long propertyId, Long ownerId) {
        checkOwnerAccess(propertyId, ownerId);
        deleteProperty(propertyId);
    }

    /**
     * Валидировать даты доступности
     */
    public void validateAvailabilityDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Необходимо указать период доступности номера.");
        }
        
        if (startDate.isAfter(endDate) || startDate.equals(endDate)) {
            throw new IllegalArgumentException("Дата окончания доступности должна быть позже даты начала.");
        }
    }

    /**
     * Создать номер с валидацией и проверкой прав
     */
    public void createRoomWithValidation(Long propertyId, Room room, LocalDate availabilityStartDate,
                                         LocalDate availabilityEndDate, Long ownerId) {
        checkOwnerAccess(propertyId, ownerId);
        
        validateAvailabilityDates(availabilityStartDate, availabilityEndDate);
        
        if (roomExists(propertyId, room.getRoomNumber())) {
            throw new IllegalArgumentException(
                "Номер комнаты \"" + room.getRoomNumber() + "\" уже существует в этом отеле. Пожалуйста, выберите другой номер.");
        }
        
        Property property = getPropertyById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
        room.setProperty(property);

        saveRoomWithAvailability(room, availabilityStartDate, availabilityEndDate);
    }

    /**
     * Обновить номер с валидацией и проверкой прав
     */
    public void updateRoomWithValidation(Long propertyId, Long roomId, Room updatedRoom,
                                         LocalDate availabilityStartDate, LocalDate availabilityEndDate, Long ownerId) {
        checkOwnerAccess(propertyId, ownerId);
        
        Room existingRoom = getRoomById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Номер не найден"));
        
        if (!existingRoom.getPropertyId().equals(propertyId)) {
            throw new IllegalArgumentException("Номер не принадлежит этому отелю");
        }
        
        if (!existingRoom.getRoomNumber().equals(updatedRoom.getRoomNumber()) && 
            roomExists(propertyId, updatedRoom.getRoomNumber())) {
            throw new IllegalArgumentException(
                "Номер комнаты \"" + updatedRoom.getRoomNumber() + "\" уже существует в этом отеле. Пожалуйста, выберите другой номер.");
        }
        
        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setCapacity(updatedRoom.getCapacity());
        existingRoom.setPricePerNight(updatedRoom.getPricePerNight());
        existingRoom.setDescription(updatedRoom.getDescription());
        
        Room savedRoom = saveRoom(existingRoom);
        
        if (availabilityStartDate != null && availabilityEndDate != null) {
            validateAvailabilityDates(availabilityStartDate, availabilityEndDate);
            
            if (hasAvailabilityConflict(roomId, availabilityStartDate, availabilityEndDate, null)) {
                throw new IllegalArgumentException(
                    "Период доступности с " + availabilityStartDate + " по " + availabilityEndDate + 
                    " конфликтует с существующими периодами доступности. Пожалуйста, выберите другой период.");
            }
            
            Availability newAvailability = new Availability(existingRoom, availabilityStartDate, availabilityEndDate, true);
            saveAvailability(newAvailability);
        }

    }

    /**
     * Удалить период доступности с проверкой прав
     */
    public void deleteAvailabilityWithOwnerCheck(Long propertyId, Long roomId, Long availabilityId, Long ownerId) {
        checkOwnerAccess(propertyId, ownerId);
        
        Availability availability = getAvailabilityById(availabilityId)
                .orElseThrow(() -> new IllegalArgumentException("Период доступности не найден"));
        
        if (!availability.getRoom().getId().equals(roomId)) {
            throw new IllegalArgumentException("Период доступности не принадлежит этому номеру");
        }
        
        deleteAvailability(availabilityId);
    }

    /**
     * Проверить, что номер принадлежит указанному отелю
     */
    public void checkRoomBelongsToProperty(Long roomId, Long propertyId) {
        Room room = getRoomById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Номер не найден"));
        
        if (!room.getPropertyId().equals(propertyId)) {
            throw new IllegalArgumentException("Номер не принадлежит этому отелю");
        }
    }

    /**
     * Получить статистику для владельца
     */
    public java.util.Map<String, Object> getOwnerStatistics(Long ownerId, BookingService bookingService) {
        List<Property> properties = getPropertiesByOwnerId(ownerId);
        List<Long> propertyIds = properties.stream()
                .map(Property::getId)
                .collect(java.util.stream.Collectors.toList());
        long totalBookings = bookingService.getBookingsForOwnerProperties(propertyIds).size();
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalProperties", properties.size());
        stats.put("totalBookings", totalBookings);
        return stats;
    }
}