package com.hotelbooking.controller;

import com.hotelbooking.dto.*;
import com.hotelbooking.mapper.*;
import com.hotelbooking.model.*;
import com.hotelbooking.service.AuthService;
import com.hotelbooking.service.BookingService;
import com.hotelbooking.service.PropertyService;
import com.hotelbooking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Контроллер админ панели
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final BookingService bookingService;
    private final PropertyService propertyService;
    private final AuthService authService;
    private final PropertyMapper propertyMapper;
    private final BookingMapper bookingMapper;
    private final UserMapper userMapper;

    @Autowired
    public AdminController(UserService userService,
                          BookingService bookingService,
                          PropertyService propertyService,
                          AuthService authService,
                          PropertyMapper propertyMapper,
                          BookingMapper bookingMapper,
                          UserMapper userMapper) {
        this.userService = userService;
        this.bookingService = bookingService;
        this.propertyService = propertyService;
        this.authService = authService;
        this.propertyMapper = propertyMapper;
        this.bookingMapper = bookingMapper;
        this.userMapper = userMapper;
    }

    @GetMapping
    public String adminDashboard(Model model, Authentication authentication) {
        long totalUsers = userService.getUserCount();
        long totalProperties = propertyService.getPropertyCount();
        long totalBookings = bookingService.getBookingCount();
        
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalProperties", totalProperties);
        model.addAttribute("totalBookings", totalBookings);
        
        List<Booking> recentBookings = bookingService.getRecentBookings(10);
        List<BookingDTO> recentBookingDTOs = recentBookings.stream()
                .map(bookingMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("recentBookings", recentBookingDTOs);
        
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        List<User> users = userService.getAllUsers();
        List<UserDTO> userDTOs = users.stream()
                .map(userMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("users", userDTOs);
        return "admin/users";
    }

    @GetMapping("/properties")
    public String properties(Model model) {
        List<Property> properties = propertyService.getAllProperties();
        List<PropertyDTO> propertyDTOs = properties.stream()
                .map(propertyMapper::toDTO)
                .collect(Collectors.toList());
        model.addAttribute("properties", propertyDTOs);
        return "admin/properties";
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        List<Booking> bookings = bookingService.getAllBookingsWithDetails();
        List<BookingDTO> bookingDTOs = bookings.stream()
                .map(bookingMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("bookings", bookingDTOs);
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/status")
    public String updateBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        bookingService.updateBookingStatus(id, status);
        return "redirect:/admin/bookings";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/properties/{id}/delete")
    public String deleteProperty(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            propertyService.deleteProperty(id);
            redirectAttributes.addFlashAttribute("success", "Отель успешно удален");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении отеля: " + e.getMessage());
        }
        return "redirect:/admin/properties";
    }
}