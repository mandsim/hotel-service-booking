package com.hotelbooking.repository;

import com.hotelbooking.model.Booking;
import com.hotelbooking.model.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с бронированиями
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    /**
     * Получить все бронирования клиента (используя путь через связь customer.id) с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.customer.id = :customerId")
    List<Booking> findByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * Получить бронирования клиента по статусу с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.customer.id = :customerId AND b.status = :status")
    List<Booking> findByCustomerIdAndStatus(@Param("customerId") Long customerId, @Param("status") BookingStatus status);
    
    /**
     * Получить все бронирования номера (используя путь через связь room.id) с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.room.id = :roomId")
    List<Booking> findByRoomId(@Param("roomId") Long roomId);
    
    /**
     * Получить активные бронирования номера (не отмененные и не отклоненные) с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.room.id = :roomId AND b.status != 'CANCELLED' AND b.status != 'REJECTED'")
    List<Booking> findActiveBookingsByRoomId(@Param("roomId") Long roomId);
    
    /**
     * Проверить пересечение дат бронирований для номера
     */
    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status != 'CANCELLED' AND b.status != 'REJECTED' " +
           "AND ((b.startDate <= :startDate AND b.endDate > :startDate) OR " +
           "(b.startDate < :endDate AND b.endDate >= :endDate) OR " +
           "(b.startDate >= :startDate AND b.endDate <= :endDate))")
    boolean existsConflictingBooking(@Param("roomId") Long roomId, 
                                     @Param("startDate") LocalDate startDate, 
                                     @Param("endDate") LocalDate endDate);
    
    /**
     * Получить бронирования недвижимости через номер с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.room.property.id = :propertyId")
    List<Booking> findByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Получить бронирования для номеров определенной недвижимости (для владельца) с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.room.property.id = :propertyId")
    List<Booking> findByRoomPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Получить бронирования для владельца по его ID с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE p.owner.id = :ownerId")
    List<Booking> findByRoomPropertyOwnerId(@Param("ownerId") Long ownerId);
    
    /**
     * Получить все бронирования с загрузкой связанных сущностей (для админ панели)
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city ORDER BY b.id DESC")
    List<Booking> findAllWithDetails();
    
    /**
     * Найти бронирование по ID с загрузкой связанных сущностей
     */
    @EntityGraph(attributePaths = {"customer", "room", "room.property", "room.property.owner", "room.property.city"})
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.customer LEFT JOIN FETCH b.room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE b.id = :id")
    Optional<Booking> findByIdWithDetails(@Param("id") Long id);
}
