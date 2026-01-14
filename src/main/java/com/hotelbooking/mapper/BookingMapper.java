package com.hotelbooking.mapper;

import com.hotelbooking.dto.BookingDTO;
import com.hotelbooking.model.Booking;
import org.springframework.stereotype.Component;

/**
 * Mapper для преобразования между Booking Entity и DTO
 */
@Component
public class BookingMapper {

    public BookingDTO toDTO(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingDTO dto = new BookingDTO();
        dto.setId(booking.getId());
        dto.setCustomerId(booking.getCustomerId());
        dto.setCustomerName(booking.getCustomer() != null ? booking.getCustomer().getName() : null);
        dto.setRoomId(booking.getRoomId());
        dto.setRoomNumber(booking.getRoom() != null ? booking.getRoom().getRoomNumber() : null);
        dto.setPropertyId(booking.getRoom() != null && booking.getRoom().getProperty() != null 
                ? booking.getRoom().getProperty().getId() : null);
        dto.setPropertyName(booking.getRoom() != null && booking.getRoom().getProperty() != null 
                ? booking.getRoom().getProperty().getName() : null);
        
        if (booking.getRoom() != null && booking.getRoom().getProperty() != null) {
            com.hotelbooking.model.Property property = booking.getRoom().getProperty();
            dto.setCityName(property.getCity() != null ? property.getCity().getName() : null);
            dto.setStreet(property.getStreet());
            dto.setNumber(property.getNumber());
        }
        
        dto.setRoomCapacity(booking.getRoom() != null ? booking.getRoom().getCapacity() : null);
        
        dto.setStartDate(booking.getStartDate());
        dto.setEndDate(booking.getEndDate());
        dto.setStatus(booking.getStatus());
        dto.setTotalPrice(booking.getTotalPrice());

        return dto;
    }
}
