package com.rentalcar.service;

import com.rentalcar.model.CarType;
import com.rentalcar.model.Reservation;
import com.rentalcar.model.User;
import com.rentalcar.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CarService carService;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository, CarService carService) {
        this.reservationRepository = reservationRepository;
        this.carService = carService;
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public List<Reservation> getReservationsByUser(User user) {
        return reservationRepository.findByUser(user);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with id: " + id));
    }

    public Reservation getReservationByIdAndUser(Long id, User user) {
        return reservationRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found or you don't have permission to access it"));
    }

    public Reservation createReservation(CarType carType, LocalDateTime startDateTime, 
                                         Integer numberOfDays, User user) {
        // Validate that start date is in the future
        if (startDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start date and time must be in the future");
        }

        // Calculate end date
        LocalDateTime endDateTime = startDateTime.plusDays(numberOfDays);

        // Check if user already has overlapping reservations
        List<Reservation> userOverlappingReservations = reservationRepository.findOverlappingReservationsByUser(
                user, startDateTime, endDateTime);
        if (!userOverlappingReservations.isEmpty()) {
            throw new IllegalStateException(
                    "You already have a reservation during this time period. Please choose a different date range.");
        }

        // Get total car count for this type
        int totalCars = carService.getCarByType(carType)
                .map(car -> car.getTotalCount())
                .orElseThrow(() -> new IllegalArgumentException("Car type " + carType + " does not exist"));

        // Check availability for the entire date range
        if (!isDateRangeAvailable(carType, startDateTime, endDateTime, totalCars)) {
            throw new IllegalStateException(
                    "No available cars of type " + carType + " for the requested date range");
        }

        // Create and save reservation - use username as customerName
        Reservation reservation = new Reservation(carType, startDateTime, numberOfDays, user.getUsername(), user);
        reservation = reservationRepository.save(reservation);

        return reservation;
    }

    /**
     * Check if there are available cars for the entire date range
     * For each day in the range, ensure that the number of overlapping reservations < total cars
     * 
     * Example: If requesting 1/10-1/12 (3 days), we check:
     * - 1/10: how many reservations are active on this day
     * - 1/11: how many reservations are active on this day  
     * - 1/12: end date (exclusive), car is returned on this day, so we don't check it
     */
    private boolean isDateRangeAvailable(CarType carType, LocalDateTime startDateTime, 
                                         LocalDateTime endDateTime, int totalCars) {
        // Get all overlapping reservations for this car type
        List<Reservation> overlappingReservations = reservationRepository.findOverlappingReservations(
                carType, startDateTime, endDateTime);

        // Check each day in the requested range (end date is exclusive - return day)
        java.time.LocalDate currentDate = startDateTime.toLocalDate();
        java.time.LocalDate endDate = endDateTime.toLocalDate();

        while (currentDate.isBefore(endDate)) {
            int reservationsOnThisDay = countReservationsOnDate(overlappingReservations, currentDate);
            
            // If all cars are reserved on this day, the date range is not available
            if (reservationsOnThisDay >= totalCars) {
                return false;
            }
            
            // Move to next day
            currentDate = currentDate.plusDays(1);
        }

        return true;
    }

    /**
     * Count how many reservations are active on a specific date
     * A reservation is active on a date if the date falls between startDate (inclusive) and endDate (exclusive)
     * 
     * Example: Reservation from 1/10 to 1/13 means car is rented on 1/10, 1/11, 1/12
     *          and returned on 1/13 (so 1/13 is not counted)
     */
    private int countReservationsOnDate(List<Reservation> reservations, java.time.LocalDate date) {
        int count = 0;
        for (Reservation reservation : reservations) {
            java.time.LocalDate resStart = reservation.getStartDateTime().toLocalDate();
            java.time.LocalDate resEnd = reservation.getEndDateTime().toLocalDate();
            
            // Check if the date falls within the reservation period
            // Start is inclusive, end is exclusive (end date is the return date)
            if (!date.isBefore(resStart) && date.isBefore(resEnd)) {
                count++;
            }
        }
        return count;
    }

    public void deleteReservation(Long id) {
        Reservation reservation = getReservationById(id); // Validate reservation exists
        CarType carType = reservation.getCarType();
        reservationRepository.deleteById(id);
        // Release the car back to inventory
        carService.releaseCar(carType);
    }

    public void deleteReservationByUser(Long id, User user) {
        Reservation reservation = getReservationByIdAndUser(id, user); // Validate reservation exists and belongs to user
        CarType carType = reservation.getCarType();
        reservationRepository.deleteById(id);
        // Release the car back to inventory
        carService.releaseCar(carType);
    }
}
