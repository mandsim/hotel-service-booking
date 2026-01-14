package com.hotelbooking.controller;

import com.hotelbooking.dto.*;
import com.hotelbooking.mapper.*;
import com.hotelbooking.model.*;
import com.hotelbooking.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Веб-контроллер для отображения страниц
 */
@Controller
public class WebController {
    
    private final PropertyService propertyService;
    private final PropertyMapper propertyMapper;
    private final RoomMapper roomMapper;
    private final CityMapper cityMapper;

    @Autowired
    public WebController(PropertyService propertyService, PropertyMapper propertyMapper, RoomMapper roomMapper, CityMapper cityMapper) {
        this.propertyService = propertyService;
        this.propertyMapper = propertyMapper;
        this.roomMapper = roomMapper;
        this.cityMapper = cityMapper;
    }

    /**
     * Главная страница
     */
    @GetMapping("/")
    public String index(Model model) {
        try {
            List<Property> properties = propertyService.getAllProperties();
            List<PropertyDTO> propertyDTOs = properties.stream()
                    .map(propertyMapper::toDTO)
                    .collect(Collectors.toList());
            model.addAttribute("properties", propertyDTOs);
            model.addAttribute("hotels", propertyDTOs);
            return "index";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке данных: " + e.getMessage());
            return "error";
        }
    }

    /**
     * Страница со списком всей недвижимости
     */
    @GetMapping("/hotels")
    public String hotels(@RequestParam(required = false) Long cityId,
                        @RequestParam(required = false) Integer capacity,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate,
                        Model model) {
        try {
            List<Property> properties = propertyService.findPropertiesWithFilters(cityId, capacity, checkInDate, checkOutDate);
            List<PropertyDTO> propertyDTOs = properties.stream()
                    .map(propertyMapper::toDTO)
                    .collect(Collectors.toList());
            
            List<City> cities = propertyService.getAllCities();
            List<CityDTO> cityDTOs = cities.stream()
                    .map(cityMapper::toDTO)
                    .collect(Collectors.toList());
            
            model.addAttribute("properties", propertyDTOs);
            model.addAttribute("hotels", propertyDTOs);
            model.addAttribute("cities", cityDTOs);
            model.addAttribute("selectedCityId", cityId);
            model.addAttribute("selectedCapacity", capacity);
            model.addAttribute("checkInDate", checkInDate);
            model.addAttribute("checkOutDate", checkOutDate);
            return "hotels";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке данных: " + e.getMessage());
            return "error";
        }
    }

    /**
     * Страница с деталями недвижимости
     */
    @GetMapping("/hotels/{id}")
    public String hotelDetails(@PathVariable Long id, Model model) {
        try {
            Optional<Property> propertyOpt = propertyService.getPropertyById(id);
            if (propertyOpt.isEmpty()) {
                model.addAttribute("error", "Недвижимость не найдена");
                return "error";
            }
            
            Property property = propertyOpt.get();
            List<Room> rooms = propertyService.getRoomsSortedByNumber(id);
            
            List<RoomDTO> roomDTOs = rooms.stream()
                    .map(roomMapper::toDTO)
                    .collect(Collectors.toList());
            
            java.util.Map<Long, List<java.util.AbstractMap.SimpleEntry<LocalDate, LocalDate>>> roomFreePeriods = 
                propertyService.getFreePeriodsForAllRooms(id);
            
            PropertyDTO propertyDTO = propertyMapper.toDTO(property);
            model.addAttribute("property", propertyDTO);
            model.addAttribute("hotel", propertyDTO);
            model.addAttribute("rooms", roomDTOs);
            model.addAttribute("roomFreePeriods", roomFreePeriods);
            return "hotel-details";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке данных: " + e.getMessage());
            return "error";
        }
    }

    /**
     * Страница бронирования
     */
    @GetMapping("/bookings/new")
    @PreAuthorize("isAuthenticated()")
    public String newBooking(@RequestParam(required = false) Long roomId, Model model,
                            org.springframework.security.core.Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        
        if (roomId == null) {
            model.addAttribute("error", "Номер не указан");
            return "booking-form";
        }
        
        try {
            PropertyService.BookingFormData formData = propertyService.getBookingFormData(roomId);
            
            model.addAttribute("room", roomMapper.toDTO(formData.getRoom()));
            PropertyDTO propertyDTO = propertyMapper.toDTO(formData.getProperty());
            model.addAttribute("property", propertyDTO);
            model.addAttribute("hotel", propertyDTO);
            model.addAttribute("freePeriods", formData.getFreePeriods());
            
            return "booking-form";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "booking-form";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке данных: " + e.getMessage());
            return "booking-form";
        }
    }
}