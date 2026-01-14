package com.hotelbooking.mapper;

import com.hotelbooking.dto.PropertyDTO;
import com.hotelbooking.model.Property;
import org.springframework.stereotype.Component;

/**
 * Mapper для преобразования между Property Entity и DTO
 */
@Component
public class PropertyMapper {

    public PropertyDTO toDTO(Property property) {
        if (property == null) {
            return null;
        }

        PropertyDTO dto = new PropertyDTO();
        dto.setId(property.getId());
        dto.setName(property.getName() != null ? property.getName() : "");
        dto.setStreet(property.getStreet() != null ? property.getStreet() : "");
        dto.setNumber(property.getNumber() != null ? property.getNumber() : "");
        dto.setDescription(property.getDescription());
        
        try {
            if (property.getCity() != null) {
                dto.setCityId(property.getCity().getId());
                dto.setCityName(property.getCity().getName());
            } else {
                dto.setCityId(null);
                dto.setCityName(null);
            }
        } catch (Exception e) {
            dto.setCityId(null);
            dto.setCityName(null);
        }
        
        try {
            if (property.getOwner() != null) {
                dto.setOwnerId(property.getOwner().getId());
                dto.setOwnerName(property.getOwner().getName());
            } else {
                dto.setOwnerId(null);
                dto.setOwnerName(null);
            }
        } catch (Exception e) {
            dto.setOwnerId(null);
            dto.setOwnerName(null);
        }

        return dto;
    }

    public Property toEntity(PropertyDTO dto) {
        if (dto == null) {
            return null;
        }

        Property property = new Property();
        property.setId(dto.getId());
        property.setName(dto.getName());
        property.setStreet(dto.getStreet());
        property.setNumber(dto.getNumber());
        property.setDescription(dto.getDescription());

        return property;
    }
}