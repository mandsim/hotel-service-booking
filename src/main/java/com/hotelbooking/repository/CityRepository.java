package com.hotelbooking.repository;

import com.hotelbooking.model.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA репозиторий для работы с городами
 */
@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    
    /**
     * Найти город по названию
     */
    Optional<City> findByName(String name);
    
    /**
     * Найти все города, отсортированные по названию
     */
    @Query("SELECT c FROM City c ORDER BY c.name ASC")
    List<City> findAllOrderByName();
    
    /**
     * Проверить существование города по названию
     */
    boolean existsByName(String name);
}
