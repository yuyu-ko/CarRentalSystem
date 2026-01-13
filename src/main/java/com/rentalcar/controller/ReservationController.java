package com.rentalcar.controller;

import com.rentalcar.model.CarType;
import com.rentalcar.model.Reservation;
import com.rentalcar.model.User;
import com.rentalcar.service.ReservationService;
import com.rentalcar.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "http://localhost:3000")
public class ReservationController {
    
    private final ReservationService reservationService;
    private final UserService userService;

    @Autowired
    public ReservationController(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        
        List<Reservation> reservations = isAdmin 
            ? reservationService.getAllReservations() 
            : reservationService.getReservationsByUser(currentUser);
        
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = getCurrentUser(authentication);
            boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
            
            Reservation reservation = isAdmin 
                ? reservationService.getReservationById(id)
                : reservationService.getReservationByIdAndUser(id, currentUser);
            
            return ResponseEntity.ok(reservation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody ReservationRequest request, Authentication authentication) {
        try {
            User currentUser = getCurrentUser(authentication);
            LocalDateTime startDateTime = parseDateTime(request.getStartDateTime());
            Reservation reservation = reservationService.createReservation(
                    request.getCarType(),
                    startDateTime,
                    request.getNumberOfDays(),
                    currentUser
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid date format: " + e.getMessage()));
        }
    }

    /**
     * Parse ISO 8601 datetime string to LocalDateTime
     * Handles formats like: 2026-01-12T10:00:00.000Z or 2026-01-12T10:00:00
     */
    private LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            throw new IllegalArgumentException("Date time string cannot be null or empty");
        }

        try {
            // Try parsing as ISO 8601 with timezone (e.g., 2026-01-12T10:00:00.000Z)
            if (dateTimeString.contains("Z") || dateTimeString.contains("+") || 
                dateTimeString.matches(".*-\\d{2}:\\d{2}$")) {
                Instant instant = Instant.parse(dateTimeString);
                return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
            }
            
            // Try parsing with ISO_DATE_TIME formatter (handles milliseconds)
            try {
                return LocalDateTime.parse(dateTimeString, DateTimeFormatter.ISO_DATE_TIME);
            } catch (DateTimeParseException e) {
                // Fallback to standard LocalDateTime format
                return LocalDateTime.parse(dateTimeString);
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + dateTimeString + 
                    ". Expected ISO 8601 format (e.g., 2026-01-12T10:00:00 or 2026-01-12T10:00:00.000Z)", e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReservation(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = getCurrentUser(authentication);
            boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
            
            if (isAdmin) {
                reservationService.deleteReservation(id);
            } else {
                reservationService.deleteReservationByUser(id, currentUser);
            }
            
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(e.getMessage()));
        }
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }

    public static class ReservationRequest {
        private CarType carType;
        private String startDateTime;
        private Integer numberOfDays;

        public CarType getCarType() {
            return carType;
        }

        public void setCarType(CarType carType) {
            this.carType = carType;
        }

        public String getStartDateTime() {
            return startDateTime;
        }

        public void setStartDateTime(String startDateTime) {
            this.startDateTime = startDateTime;
        }

        public Integer getNumberOfDays() {
            return numberOfDays;
        }

        public void setNumberOfDays(Integer numberOfDays) {
            this.numberOfDays = numberOfDays;
        }
    }

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
