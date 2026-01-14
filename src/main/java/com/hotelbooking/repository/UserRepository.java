package com.hotelbooking.repository;

import com.hotelbooking.model.User;
import com.hotelbooking.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с пользователями
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Найти пользователя по email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Проверить существование пользователя по email
     */
    boolean existsByEmail(String email);
    
    /**
     * Найти пользователей по роли
     */
    @Query("SELECT u FROM User u WHERE u.role = :role")
    List<User> findByRole(@Param("role") UserRole role);
}
