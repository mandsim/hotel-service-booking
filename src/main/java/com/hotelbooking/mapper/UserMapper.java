package com.hotelbooking.mapper;

import com.hotelbooking.dto.UserDTO;
import com.hotelbooking.model.User;
import com.hotelbooking.model.Customer;
import org.springframework.stereotype.Component;

/**
 * Mapper для преобразования между User Entity и DTO
 */
@Component
public class UserMapper {

    public UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        
        if (user instanceof Customer customer) {
            dto.setPhone(customer.getPhone());
        }

        return dto;
    }

}
