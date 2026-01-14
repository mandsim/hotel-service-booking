package com.hotelbooking.mapper;

import com.hotelbooking.dto.CityDTO;
import com.hotelbooking.model.City;
import org.springframework.stereotype.Component;

/**
 * Mapper для преобразования между City Entity и DTO
 */
@Component
public class CityMapper {

    public CityDTO toDTO(City city) {
        if (city == null) {
            return null;
        }

        CityDTO dto = new CityDTO();
        dto.setId(city.getId());
        dto.setName(city.getName());
        dto.setCreatedAt(city.getCreatedAt());

        return dto;
    }
}
