package com.hotelbooking.repository;

import com.hotelbooking.model.Room;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с номерами
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    /**
     * Получить все номера недвижимости с загрузкой property (для избежания LazyInitializationException)
     */
    @EntityGraph(attributePaths = {"property", "property.owner"})
    @Query("SELECT r FROM Room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner WHERE p.id = :propertyId")
    List<Room> findByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Получить номер по номеру комнаты в недвижимости с загрузкой property
     */
    @EntityGraph(attributePaths = {"property", "property.owner"})
    @Query("SELECT r FROM Room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner WHERE p.id = :propertyId AND r.roomNumber = :roomNumber")
    Optional<Room> findByPropertyIdAndRoomNumber(@Param("propertyId") Long propertyId, @Param("roomNumber") String roomNumber);
    
    /**
     * Проверить существует ли номер с таким номером в недвижимости
     */
    @Query("SELECT COUNT(r) > 0 FROM Room r WHERE r.property.id = :propertyId AND r.roomNumber = :roomNumber")
    boolean existsByPropertyIdAndRoomNumber(@Param("propertyId") Long propertyId, @Param("roomNumber") String roomNumber);
    
    /**
     * Поиск номеров по вместимости с загрузкой property
     */
    @EntityGraph(attributePaths = {"property", "property.owner"})
    @Query("SELECT r FROM Room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner WHERE p.id = :propertyId AND r.capacity >= :minCapacity")
    List<Room> findByPropertyIdAndCapacityGreaterThanEqual(@Param("propertyId") Long propertyId, @Param("minCapacity") Integer minCapacity);
    
    /**
     * Найти номер по ID с загрузкой property
     */
    @Override
    @EntityGraph(attributePaths = {"property", "property.owner"})
    @Query("SELECT r FROM Room r LEFT JOIN FETCH r.property p LEFT JOIN FETCH p.owner WHERE r.id = :id")
    Optional<Room> findById(@Param("id") Long id);
}
