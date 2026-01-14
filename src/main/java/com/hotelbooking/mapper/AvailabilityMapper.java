package com.hotelbooking.mapper;

import com.hotelbooking.dto.AvailabilityDTO;
import com.hotelbooking.model.Availability;
import org.springframework.stereotype.Component;

/**
 * Mapper для преобразования между Availability Entity и DTO
 */
@Component
public class AvailabilityMapper {

    public AvailabilityDTO toDTO(Availability availability) {
        if (availability == null) {
            return null;
        }

        AvailabilityDTO dto = new AvailabilityDTO();
        dto.setId(availability.getId());
        dto.setRoomId(availability.getRoom() != null ? availability.getRoom().getId() : null);
        dto.setRoomNumber(availability.getRoom() != null ? availability.getRoom().getRoomNumber() : null);
        dto.setStartDate(availability.getStartDate());
        dto.setEndDate(availability.getEndDate());
        dto.setIsAvailable(availability.getIsAvailable());

        return dto;
    }
}
