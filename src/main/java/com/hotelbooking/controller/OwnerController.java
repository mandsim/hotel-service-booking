package com.hotelbooking.controller;

import com.hotelbooking.model.*;
import com.hotelbooking.service.AuthService;
import com.hotelbooking.service.PropertyService;
import com.hotelbooking.service.BookingService;
import com.hotelbooking.dto.*;
import com.hotelbooking.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Контроллер панели владельца отеля
 */
@Controller
@RequestMapping("/owner")
@PreAuthorize("hasRole('OWNER')")
public class OwnerController {

    private final AuthService authService;
    private final PropertyService propertyService;
    private final BookingService bookingService;
    private final PropertyMapper propertyMapper;
    private final RoomMapper roomMapper;
    private final BookingMapper bookingMapper;
    private final CityMapper cityMapper;
    private final AvailabilityMapper availabilityMapper;
    private final UserMapper userMapper;

    @Autowired
    public OwnerController(AuthService authService,
                         PropertyService propertyService,
                         BookingService bookingService,
                         PropertyMapper propertyMapper,
                         RoomMapper roomMapper,
                         BookingMapper bookingMapper,
                         CityMapper cityMapper,
                         AvailabilityMapper availabilityMapper,
                         UserMapper userMapper) {
        this.authService = authService;
        this.propertyService = propertyService;
        this.bookingService = bookingService;
        this.propertyMapper = propertyMapper;
        this.roomMapper = roomMapper;
        this.bookingMapper = bookingMapper;
        this.cityMapper = cityMapper;
        this.availabilityMapper = availabilityMapper;
        this.userMapper = userMapper;
    }

    @GetMapping
    public String ownerDashboard(Model model, Authentication authentication) {
        Owner owner = authService.getOwnerByEmail(authentication.getName());
        
        List<Property> properties = propertyService.getPropertiesByOwnerId(owner.getId());
        
        List<PropertyDTO> propertyDTOs = properties.stream()
                .map(propertyMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        
        java.util.Map<String, Object> stats = propertyService.getOwnerStatistics(owner.getId(), bookingService);
        
        model.addAttribute("owner", userMapper.toDTO(owner));
        model.addAttribute("properties", propertyDTOs);
        model.addAttribute("totalProperties", stats.get("totalProperties"));
        model.addAttribute("totalBookings", stats.get("totalBookings"));
        
        return "owner/dashboard";
    }

    @GetMapping("/properties")
    public String properties(Model model, Authentication authentication) {
        Owner owner = authService.getOwnerByEmail(authentication.getName());
        
        List<Property> properties = propertyService.getPropertiesByOwnerId(owner.getId());
        List<PropertyDTO> propertyDTOs = properties.stream()
                .map(propertyMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("properties", propertyDTOs);
        return "owner/properties";
    }

    @GetMapping("/properties/new")
    public String newPropertyForm(Model model) {
        model.addAttribute("property", new PropertyDTO());
        List<City> cities = propertyService.getAllCities();
        List<CityDTO> cityDTOs = cities.stream()
                .map(cityMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("cities", cityDTOs);
        return "owner/property-form";
    }

    @PostMapping("/properties")
    public String createProperty(@ModelAttribute PropertyDTO propertyDTO,
                                @RequestParam Long cityId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            
            Property property = propertyMapper.toEntity(propertyDTO);
            property.setOwner(owner);
            
            propertyService.createPropertyForOwner(property, owner.getId(), cityId);
            
            redirectAttributes.addFlashAttribute("success", "Отель \"" + propertyDTO.getName() + "\" успешно создан.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/owner/properties";
    }

    @GetMapping("/properties/{id}/edit")
    public String editPropertyForm(@PathVariable Long id, Model model, 
                                   Authentication authentication) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            propertyService.checkOwnerAccess(id, owner.getId());
            
            Property property = propertyService.getPropertyById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
            
            PropertyDTO propertyDTO = propertyMapper.toDTO(property);
            model.addAttribute("property", propertyDTO);
            List<City> cities = propertyService.getAllCities();
            List<CityDTO> cityDTOs = cities.stream()
                    .map(cityMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
            model.addAttribute("cities", cityDTOs);
            return "owner/property-form";
        } catch (IllegalArgumentException e) {
            return "redirect:/owner/properties";
        }
    }

    @PostMapping("/properties/{id}")
    public String updateProperty(@PathVariable Long id, 
                                @ModelAttribute PropertyDTO propertyDTO,
                                @RequestParam Long cityId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            
            Property property = propertyMapper.toEntity(propertyDTO);
            propertyService.updatePropertyForOwner(id, property, owner.getId(), cityId);
            
            redirectAttributes.addFlashAttribute("success", "Отель \"" + propertyDTO.getName() + "\" успешно обновлен.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/owner/properties";
    }

    @GetMapping("/properties/{id}/rooms")
    public String propertyRooms(@PathVariable Long id, Model model,
                               Authentication authentication) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            propertyService.checkOwnerAccess(id, owner.getId());
            
            Property property = propertyService.getPropertyById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
            
            List<Room> rooms = propertyService.getRoomsSortedByNumber(id);
            
            PropertyDTO propertyDTO = propertyMapper.toDTO(property);
            List<RoomDTO> roomDTOs = rooms.stream()
                    .map(roomMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
            model.addAttribute("property", propertyDTO);
            model.addAttribute("rooms", roomDTOs);
            return "owner/rooms";
        } catch (IllegalArgumentException e) {
            return "redirect:/owner/properties";
        }
    }

    @PostMapping("/properties/{id}/delete")
    public String deleteProperty(@PathVariable Long id, 
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            propertyService.deletePropertyForOwner(id, owner.getId());
            redirectAttributes.addFlashAttribute("success", "Отель успешно удален");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении отеля: " + e.getMessage());
        }
        return "redirect:/owner/properties";
    }

    @GetMapping("/properties/{propertyId}/rooms/new")
    public String newRoomForm(@PathVariable Long propertyId, Model model,
                             Authentication authentication) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            propertyService.checkOwnerAccess(propertyId, owner.getId());
            
            Property property = propertyService.getPropertyById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
            
            PropertyDTO propertyDTO = propertyMapper.toDTO(property);
            model.addAttribute("property", propertyDTO);
            if (!model.containsAttribute("room")) {
                model.addAttribute("room", new RoomDTO());
            }
            return "owner/room-form";
        } catch (IllegalArgumentException e) {
            return "redirect:/owner/properties";
        }
    }

    @GetMapping("/properties/{propertyId}/rooms/{roomId}/edit")
    public String editRoomForm(@PathVariable Long propertyId, 
                              @PathVariable Long roomId,
                              Model model,
                              Authentication authentication) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            propertyService.checkOwnerAccess(propertyId, owner.getId());
            
            Property property = propertyService.getPropertyById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Недвижимость не найдена"));
            
            propertyService.checkRoomBelongsToProperty(roomId, propertyId);
            
            Room room = propertyService.getRoomById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Номер не найден"));
            
            List<Availability> availabilities = propertyService.getAvailablePeriods(roomId);
            List<AvailabilityDTO> availabilityDTOs = availabilities.stream()
                    .map(availabilityMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
            
            PropertyDTO propertyDTO = propertyMapper.toDTO(property);
            RoomDTO roomDTO = roomMapper.toDTO(room);
            model.addAttribute("property", propertyDTO);
            model.addAttribute("room", roomDTO);
            model.addAttribute("availabilities", availabilityDTOs);
            model.addAttribute("isEdit", true);
            
            return "owner/room-form";
        } catch (IllegalArgumentException e) {
            return "redirect:/owner/properties";
        }
    }

    @PostMapping("/properties/{propertyId}/rooms/{roomId}/availabilities/{availabilityId}/delete")
    public String deleteAvailability(@PathVariable Long propertyId,
                                    @PathVariable Long roomId,
                                    @PathVariable Long availabilityId,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            propertyService.deleteAvailabilityWithOwnerCheck(propertyId, roomId, availabilityId, owner.getId());
            redirectAttributes.addFlashAttribute("success", "Период доступности успешно удален");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении периода доступности: " + e.getMessage());
        }
        
        return "redirect:/owner/properties/" + propertyId + "/rooms/" + roomId + "/edit";
    }

    @PostMapping("/properties/{propertyId}/rooms")
    public String createRoom(@PathVariable Long propertyId, 
                            @ModelAttribute RoomDTO roomDTO,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availabilityStartDate,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availabilityEndDate,
                            Authentication authentication, 
                            RedirectAttributes redirectAttributes) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            Room room = roomMapper.toEntity(roomDTO);
            propertyService.createRoomWithValidation(propertyId, room, availabilityStartDate, availabilityEndDate, owner.getId());
            
            redirectAttributes.addFlashAttribute("success", 
                "Номер \"" + roomDTO.getRoomNumber() + "\" успешно создан с периодом доступности с " + 
                availabilityStartDate + " по " + availabilityEndDate + ".");
            return "redirect:/owner/properties/" + propertyId + "/rooms";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("room", roomDTO);
            redirectAttributes.addFlashAttribute("availabilityStartDate", availabilityStartDate);
            redirectAttributes.addFlashAttribute("availabilityEndDate", availabilityEndDate);
            return "redirect:/owner/properties/" + propertyId + "/rooms/new";
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", 
                "Номер комнаты \"" + roomDTO.getRoomNumber() + "\" уже существует в этом отеле. Пожалуйста, выберите другой номер.");
            redirectAttributes.addFlashAttribute("room", roomDTO);
            redirectAttributes.addFlashAttribute("availabilityStartDate", availabilityStartDate);
            redirectAttributes.addFlashAttribute("availabilityEndDate", availabilityEndDate);
            return "redirect:/owner/properties/" + propertyId + "/rooms/new";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Ошибка при создании номера: " + e.getMessage());
            redirectAttributes.addFlashAttribute("room", roomDTO);
            redirectAttributes.addFlashAttribute("availabilityStartDate", availabilityStartDate);
            redirectAttributes.addFlashAttribute("availabilityEndDate", availabilityEndDate);
            return "redirect:/owner/properties/" + propertyId + "/rooms/new";
        }
    }

    @PostMapping("/properties/{propertyId}/rooms/{roomId}")
    public String updateRoom(@PathVariable Long propertyId,
                            @PathVariable Long roomId,
                            @ModelAttribute RoomDTO roomDTO,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availabilityStartDate,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availabilityEndDate,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Owner owner = authService.getOwnerByEmail(authentication.getName());
            Room room = roomMapper.toEntity(roomDTO);
            propertyService.updateRoomWithValidation(propertyId, roomId, room, availabilityStartDate, availabilityEndDate, owner.getId());
            
            redirectAttributes.addFlashAttribute("success", 
                "Номер \"" + roomDTO.getRoomNumber() + "\" успешно обновлен.");
            return "redirect:/owner/properties/" + propertyId + "/rooms";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("room", roomDTO);
            redirectAttributes.addFlashAttribute("availabilityStartDate", availabilityStartDate);
            redirectAttributes.addFlashAttribute("availabilityEndDate", availabilityEndDate);
            return "redirect:/owner/properties/" + propertyId + "/rooms/" + roomId + "/edit";
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", 
                "Ошибка при обновлении номера: " + e.getMessage());
            redirectAttributes.addFlashAttribute("room", roomDTO);
            return "redirect:/owner/properties/" + propertyId + "/rooms/" + roomId + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Ошибка при обновлении номера: " + e.getMessage());
            redirectAttributes.addFlashAttribute("room", roomDTO);
            return "redirect:/owner/properties/" + propertyId + "/rooms/" + roomId + "/edit";
        }
    }

    @GetMapping("/bookings")
    public String bookings(Model model, Authentication authentication) {
        Owner owner = authService.getOwnerByEmail(authentication.getName());
        
        List<Booking> allBookings = bookingService.getBookingsForOwner(owner.getId());
        List<BookingDTO> bookingDTOs = allBookings.stream()
                .map(bookingMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        
        model.addAttribute("bookings", bookingDTOs);
        return "owner/bookings";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirmBooking(@PathVariable Long id, Authentication authentication) {
        Owner owner = authService.getOwnerByEmail(authentication.getName());
        bookingService.updateBookingStatusWithOwnerCheck(id, BookingStatus.CONFIRMED, owner.getId());
        return "redirect:/owner/bookings";
    }

    @PostMapping("/bookings/{id}/reject")
    public String rejectBooking(@PathVariable Long id, Authentication authentication) {
        Owner owner = authService.getOwnerByEmail(authentication.getName());
        bookingService.updateBookingStatusWithOwnerCheck(id, BookingStatus.REJECTED, owner.getId());
        return "redirect:/owner/bookings";
    }
}