package com.hotelbooking.repository;

import com.hotelbooking.model.Property;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA репозиторий для работы с недвижимостью (Property)
 */
@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    
    /**
     * Найти все недвижимости с загрузкой владельца и города (для избежания LazyInitializationException)
     */
    @Override
    @EntityGraph(attributePaths = {"owner", "city"})
    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city")
    List<Property> findAll();
    
    /**
     * Поиск недвижимости по адресу (поиск по городу, улице или номеру) с загрузкой владельца и города
     */
    @EntityGraph(attributePaths = {"owner", "city"})
    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city " +
           "WHERE LOWER(p.city.name) LIKE LOWER(CONCAT('%', :address, '%')) " +
           "OR LOWER(p.street) LIKE LOWER(CONCAT('%', :address, '%')) " +
           "OR LOWER(p.number) LIKE LOWER(CONCAT('%', :address, '%'))")
    List<Property> findByAddressContainingIgnoreCase(@Param("address") String address);
    
    /**
     * Поиск недвижимости по названию (с игнорированием регистра) с загрузкой владельца и города
     */
    @EntityGraph(attributePaths = {"owner", "city"})
    List<Property> findByNameContainingIgnoreCase(String name);
    
    /**
     * Поиск недвижимости по владельцу с загрузкой владельца и города
     */
    @EntityGraph(attributePaths = {"owner", "city"})
    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE p.owner.id = :ownerId")
    List<Property> findByOwnerId(@Param("ownerId") Long ownerId);
    
    /**
     * Найти недвижимость по ID с загрузкой владельца и города
     */
    @EntityGraph(attributePaths = {"owner", "city"})
    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE p.id = :id")
    java.util.Optional<Property> findByIdWithOwner(@Param("id") Long id);
    
    /**
     * Поиск недвижимости по городу с загрузкой владельца и города
     */
    @EntityGraph(attributePaths = {"owner", "city"})
    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner LEFT JOIN FETCH p.city WHERE p.city.id = :cityId")
    List<Property> findByCityId(@Param("cityId") Long cityId);
}