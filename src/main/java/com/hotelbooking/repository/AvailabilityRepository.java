package com.hotelbooking.repository;

import com.hotelbooking.model.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Репозиторий для работы с доступностью номеров
 */
@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    
    /**
     * Получить все периоды доступности номера
     */
    @Query("SELECT a FROM Availability a WHERE a.room.id = :roomId")
    List<Availability> findByRoomId(@Param("roomId") Long roomId);
    
    /**
     * Получить доступные периоды номера
     */
    @Query("SELECT a FROM Availability a WHERE a.room.id = :roomId AND a.isAvailable = true")
    List<Availability> findAvailableByRoomId(@Param("roomId") Long roomId);
    
    /**
     * Проверить доступность на даты
     */
    @Query("SELECT COUNT(a) > 0 FROM Availability a WHERE a.room.id = :roomId " +
           "AND a.isAvailable = true " +
           "AND a.startDate <= :startDate AND a.endDate >= :endDate")
    boolean isAvailableForDates(@Param("roomId") Long roomId, 
                               @Param("startDate") LocalDate startDate, 
                               @Param("endDate") LocalDate endDate);
}