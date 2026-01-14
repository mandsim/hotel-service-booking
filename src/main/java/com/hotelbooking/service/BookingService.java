package com.hotelbooking.service;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.RoomRepository;
import com.hotelbooking.repository.CustomerRepository;
import com.hotelbooking.repository.AvailabilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для работы с бронированиями
 */
@Service
@Transactional
public class BookingService {
    
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final CustomerRepository customerRepository;
    private final AvailabilityRepository availabilityRepository;

    @Autowired
    public BookingService(BookingRepository bookingRepository, 
                         RoomRepository roomRepository,
                         CustomerRepository customerRepository,
                         AvailabilityRepository availabilityRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.customerRepository = customerRepository;
        this.availabilityRepository = availabilityRepository;
    }

    public Booking createBooking(Long customerId, Long roomId, 
                                   LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate) || startDate.equals(endDate)) {
            throw new IllegalArgumentException("Дата окончания должна быть позже даты начала");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден: " + customerId));
        
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Номер не найден: " + roomId));

        if (!room.isAvailable(startDate, endDate)) {
            List<Availability> availablePeriods = availabilityRepository.findAvailableByRoomId(roomId);
            if (availablePeriods.isEmpty()) {
                throw new IllegalArgumentException("Комната недоступна на выбранные даты. Периоды доступности не установлены.");
            }
            
            String periodsInfo = availablePeriods.stream()
                    .limit(3)
                    .map(av -> av.getStartDate() + " - " + av.getEndDate())
                    .collect(java.util.stream.Collectors.joining(", "));
            
            if (availablePeriods.size() > 3) {
                periodsInfo += " и еще " + (availablePeriods.size() - 3) + " период(ов)";
            }
            
            throw new IllegalArgumentException(
                String.format("Комната недоступна на выбранные даты (%s - %s). " +
                            "Весь период бронирования должен полностью входить в доступные диапазоны. " +
                            "Доступные периоды: %s", 
                            startDate, endDate, periodsInfo));
        }

        if (bookingRepository.existsConflictingBooking(roomId, startDate, endDate)) {
            throw new IllegalArgumentException("Комната уже забронирована на выбранные даты");
        }

        Booking booking = customer.makeBooking(room, startDate, endDate);
        booking.calculatePrice();

        return bookingRepository.save(booking);
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getCustomerBookings(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    public Booking updateBookingStatus(Long bookingId, BookingStatus status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено: " + bookingId));
        
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено: " + bookingId));
        
        booking.cancel();
        return bookingRepository.save(booking);
    }

    public boolean checkRoomAvailability(Long roomId, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate) || startDate.equals(endDate)) {
            return false;
        }
        
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty()) {
            return false;
        }
        
        Room room = roomOpt.get();
        // Используем метод Room.isAvailable()
        return room.isAvailable(startDate, endDate) && 
               !bookingRepository.existsConflictingBooking(roomId, startDate, endDate);
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    /**
     * Получить все бронирования с деталями (для админ панели)
     */
    public List<Booking> getAllBookingsWithDetails() {
        return bookingRepository.findAllWithDetails();
    }

    /**
     * Получить бронирование по ID с деталями
     */
    public Optional<Booking> getBookingByIdWithDetails(Long id) {
        return bookingRepository.findByIdWithDetails(id);
    }

    /**
     * Получить количество бронирований
     */
    public long getBookingCount() {
        return bookingRepository.count();
    }

    /**
     * Получить бронирования для отелей владельца
     */
    public List<Booking> getBookingsForOwnerProperties(List<Long> propertyIds) {
        return propertyIds.stream()
                .flatMap(propertyId -> bookingRepository.findByRoomPropertyId(propertyId).stream())
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Получить бронирования для владельца по его ID
     */
    public List<Booking> getBookingsForOwner(Long ownerId) {
        // Получаем все propertyIds владельца и затем бронирования
        // Это упрощает контроллер
        return bookingRepository.findByRoomPropertyOwnerId(ownerId);
    }

    /**
     * Обновить статус бронирования с проверкой прав владельца
     */
    public void updateBookingStatusWithOwnerCheck(Long bookingId, BookingStatus status, Long ownerId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElse(bookingRepository.findById(bookingId)
                        .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено")));
        if (booking.getRoom() != null && 
            booking.getRoom().getProperty() != null && 
            booking.getRoom().getProperty().getOwner() != null &&
            !booking.getRoom().getProperty().getOwner().getId().equals(ownerId)) {
            throw new IllegalArgumentException("Недостаточно прав для изменения статуса бронирования");
        }

        booking.setStatus(status);
        bookingRepository.save(booking);
    }

    /**
     * Получить последние N бронирований
     */
    public List<Booking> getRecentBookings(int limit) {
        List<Booking> allBookings = getAllBookingsWithDetails();
        return allBookings.stream()
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Получить бронирования клиента, отсортированные по статусу
     * Порядок: CONFIRMED -> PENDING -> REJECTED -> CANCELLED
     */
    public List<Booking> getCustomerBookingsSortedByStatus(Long customerId) {
        List<Booking> bookings = getCustomerBookings(customerId);
        bookings.sort((b1, b2) -> {
            int order1 = getStatusOrder(b1.getStatus());
            int order2 = getStatusOrder(b2.getStatus());
            return Integer.compare(order1, order2);
        });
        return bookings;
    }

    /**
     * Получить порядок сортировки для статуса бронирования
     */
    private int getStatusOrder(BookingStatus status) {
        switch (status) {
            case CONFIRMED:
                return 1; // Успешные - первыми
            case PENDING:
                return 2; // Отправленные - вторыми
            case REJECTED:
                return 3; // Отклоненные - третьими
            case CANCELLED:
                return 4; // Отмененные - последними
            default:
                return 99; // Неизвестные статусы - в конец
        }
    }

    /**
     * Отменить бронирование с проверкой прав клиента
     */
    public void cancelBookingWithCustomerCheck(Long bookingId, Long customerId) {
        Booking booking = getBookingById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено"));
        
        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Недостаточно прав для отмены бронирования");
        }

        cancelBooking(bookingId);
    }

    /**
     * Проверить, является ли пользователь клиентом
     */
    public boolean isCustomer(User user) {
        return user instanceof Customer;
    }

    /**
     * Создать бронирование для клиента (с проверкой типа пользователя)
     */
    public Booking createBookingForCustomer(User user, Long roomId, String startDate, String endDate) {
        if (!isCustomer(user)) {
            throw new IllegalArgumentException("Только клиенты могут создавать бронирования");
        }
        
        Customer customer = (Customer) user;
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        return createBooking(customer.getId(), roomId, start, end);
    }
}
