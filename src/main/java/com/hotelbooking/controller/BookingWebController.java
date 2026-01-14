package com.hotelbooking.controller;

import com.hotelbooking.model.*;
import com.hotelbooking.service.AuthService;
import com.hotelbooking.service.BookingService;
import com.hotelbooking.service.PropertyService;
import com.hotelbooking.dto.BookingDTO;
import com.hotelbooking.mapper.BookingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Веб-контроллер для обработки бронирований через веб-интерфейс
 */
@Controller
@RequestMapping("/bookings")
public class BookingWebController {

    private final BookingService bookingService;
    private final PropertyService propertyService;
    private final AuthService authService;
    private final BookingMapper bookingMapper;

    @Autowired
    public BookingWebController(BookingService bookingService,
                                PropertyService propertyService,
                                AuthService authService,
                                BookingMapper bookingMapper) {
        this.bookingService = bookingService;
        this.propertyService = propertyService;
        this.authService = authService;
        this.bookingMapper = bookingMapper;
    }

    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public String createBooking(@RequestParam Long roomId,
                               @RequestParam String startDate,
                               @RequestParam String endDate,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            User user = authService.getCurrentUser(authentication.getName());
            Booking booking = bookingService.createBookingForCustomer(user, roomId, startDate, endDate);
            
            redirectAttributes.addFlashAttribute("success", "Бронирование создано успешно! ID: " + booking.getId());
            return "redirect:/bookings/my";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при создании бронирования: " + e.getMessage());
            if (roomId != null) {
                return "redirect:/bookings/new?roomId=" + roomId;
            }
            return "redirect:/hotels";
        }
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public String myBookings(Model model, Authentication authentication) {
        User user = authService.getCurrentUser(authentication.getName());
        if (!bookingService.isCustomer(user)) {
            return "redirect:/";
        }
        
        Customer customer = (Customer) user;
        List<Booking> bookings = bookingService.getCustomerBookingsSortedByStatus(customer.getId());
        List<BookingDTO> bookingDTOs = bookings.stream()
                .map(bookingMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        
        model.addAttribute("bookings", bookingDTOs);
        return "bookings/my-bookings";
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public String cancelBooking(@PathVariable Long id, 
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            User user = authService.getCurrentUser(authentication.getName());
            if (!bookingService.isCustomer(user)) {
                redirectAttributes.addFlashAttribute("error", "Только клиенты могут отменять бронирования");
                return "redirect:/bookings/my";
            }
            
            Customer customer = (Customer) user;
            bookingService.cancelBookingWithCustomerCheck(id, customer.getId());
            redirectAttributes.addFlashAttribute("success", "Бронирование отменено");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при отмене бронирования: " + e.getMessage());
        }
        return "redirect:/bookings/my";
    }
}