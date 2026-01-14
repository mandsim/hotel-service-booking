package com.hotelbooking.mapper;

import com.hotelbooking.dto.RoomDTO;
import com.hotelbooking.model.Room;
import org.springframework.stereotype.Component;

/**
 * Mapper для преобразования между Room Entity и DTO
 */
@Component
public class RoomMapper {

    public RoomDTO toDTO(Room room) {
        if (room == null) {
            return null;
        }

        try {
            RoomDTO dto = new RoomDTO();
            dto.setId(room.getId());
            
            try {
                Long propertyId = room.getPropertyId();
                dto.setPropertyId(propertyId);
            } catch (Exception e) {
                dto.setPropertyId(null);
            }
            
            dto.setRoomNumber(room.getRoomNumber());
            dto.setCapacity(room.getCapacity());
            dto.setPricePerNight(room.getPricePerNight());
            dto.setDescription(room.getDescription());

            return dto;
        } catch (Exception e) {
            RoomDTO dto = new RoomDTO();
            dto.setId(room.getId());
            dto.setRoomNumber(room.getRoomNumber());
            dto.setCapacity(room.getCapacity());
            dto.setPricePerNight(room.getPricePerNight());
            dto.setDescription(room.getDescription());
            return dto;
        }
    }

    public Room toEntity(RoomDTO dto) {
        if (dto == null) {
            return null;
        }

        Room room = new Room();
        room.setId(dto.getId());
        room.setRoomNumber(dto.getRoomNumber());
        room.setCapacity(dto.getCapacity());
        room.setPricePerNight(dto.getPricePerNight());
        room.setDescription(dto.getDescription());

        return room;
    }
}
