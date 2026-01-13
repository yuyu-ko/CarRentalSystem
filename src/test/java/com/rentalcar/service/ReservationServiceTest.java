package com.rentalcar.service;

import com.rentalcar.model.Car;
import com.rentalcar.model.CarType;
import com.rentalcar.model.Reservation;
import com.rentalcar.model.Role;
import com.rentalcar.model.User;
import com.rentalcar.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CarService carService;

    @InjectMocks
    private ReservationService reservationService;

    private Car sedanCar;
    private User testUser;
    private LocalDateTime futureDateTime;
    private LocalDateTime pastDateTime;

    @BeforeEach
    void setUp() {
        sedanCar = new Car(CarType.SEDAN, 5);
        sedanCar.setId(1L);
        sedanCar.setAvailableCount(5);
        
        testUser = new User("testuser", "password", Role.USER);
        testUser.setId(1L);
        
        futureDateTime = LocalDateTime.now().plusDays(1);
        pastDateTime = LocalDateTime.now().minusDays(1);
    }

    @Test
    void testGetAllReservations() {
        User user1 = new User("john", "password", Role.USER);
        User user2 = new User("jane", "password", Role.USER);
        Reservation reservation1 = new Reservation(CarType.SEDAN, futureDateTime, 3, "John Doe", user1);
        Reservation reservation2 = new Reservation(CarType.SUV, futureDateTime.plusDays(5), 2, "Jane Smith", user2);
        List<Reservation> reservations = Arrays.asList(reservation1, reservation2);
        
        when(reservationRepository.findAll()).thenReturn(reservations);

        List<Reservation> result = reservationService.getAllReservations();

        assertEquals(2, result.size());
        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    void testGetReservationById_Success() {
        Reservation reservation = new Reservation(CarType.SEDAN, futureDateTime, 3, "John Doe", testUser);
        reservation.setId(1L);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        Reservation result = reservationService.getReservationById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getCustomerName());
    }

    @Test
    void testGetReservationsByUser() {
        Reservation reservation1 = new Reservation(CarType.SEDAN, futureDateTime, 3, "testuser", testUser);
        Reservation reservation2 = new Reservation(CarType.SUV, futureDateTime.plusDays(5), 2, "testuser", testUser);
        List<Reservation> reservations = Arrays.asList(reservation1, reservation2);
        
        when(reservationRepository.findByUser(testUser)).thenReturn(reservations);

        List<Reservation> result = reservationService.getReservationsByUser(testUser);

        assertEquals(2, result.size());
        verify(reservationRepository, times(1)).findByUser(testUser);
    }

    @Test
    void testGetReservationByIdAndUser_Success() {
        Reservation reservation = new Reservation(CarType.SEDAN, futureDateTime, 3, "testuser", testUser);
        reservation.setId(1L);
        
        when(reservationRepository.findByIdAndUser(1L, testUser)).thenReturn(Optional.of(reservation));

        Reservation result = reservationService.getReservationByIdAndUser(1L, testUser);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(testUser, result.getUser());
    }

    @Test
    void testGetReservationByIdAndUser_NotFound() {
        when(reservationRepository.findByIdAndUser(1L, testUser)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.getReservationByIdAndUser(1L, testUser);
        });
    }

    @Test
    void testGetReservationById_NotFound() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.getReservationById(1L);
        });
    }

    @Test
    void testCreateReservation_Success() {
        LocalDateTime startDateTime = futureDateTime;
        int numberOfDays = 3;

        // Mock no overlapping reservations for user
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        // Mock no overlapping reservations for car type
        when(reservationRepository.findOverlappingReservations(
                eq(CarType.SEDAN), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        when(carService.getCarByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));
        
        Reservation savedReservation = new Reservation(CarType.SEDAN, startDateTime, numberOfDays, testUser.getUsername(), testUser);
        savedReservation.setId(1L);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        Reservation result = reservationService.createReservation(
                CarType.SEDAN, startDateTime, numberOfDays, testUser);

        assertNotNull(result);
        assertEquals(CarType.SEDAN, result.getCarType());
        assertEquals(startDateTime, result.getStartDateTime());
        assertEquals(numberOfDays, result.getNumberOfDays());
        assertEquals(testUser.getUsername(), result.getCustomerName());
        assertEquals(testUser, result.getUser());
        assertNotNull(result.getEndDateTime());
        
        verify(reservationRepository, times(1)).save(any(Reservation.class));
        verify(reservationRepository, times(1)).findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void testCreateReservation_PastDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.createReservation(
                    CarType.SEDAN, pastDateTime, 3, testUser);
        });
        
        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(reservationRepository, never()).findOverlappingReservationsByUser(any(), any(), any());
    }

    @Test
    void testCreateReservation_UserOverlappingReservation() {
        LocalDateTime startDateTime = futureDateTime;
        
        // Mock existing overlapping reservation for the same user
        Reservation existingReservation = new Reservation(CarType.SEDAN, startDateTime, 2, testUser.getUsername(), testUser);
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(existingReservation));

        assertThrows(IllegalStateException.class, () -> {
            reservationService.createReservation(
                    CarType.SEDAN, startDateTime, 3, testUser);
        });
        
        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(carService, never()).getCarByType(any());
    }

    @Test
    void testCreateReservation_NoAvailableCars() {
        LocalDateTime startDateTime = futureDateTime;
        
        // Mock no overlapping reservations for user
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        // Mock overlapping reservations that exceed available cars (5 reservations for 5 cars)
        List<Reservation> overlappingReservations = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            User otherUser = new User("user" + i, "password", Role.USER);
            Reservation res = new Reservation(CarType.SEDAN, startDateTime, 3, "user" + i, otherUser);
            overlappingReservations.add(res);
        }
        
        when(reservationRepository.findOverlappingReservations(
                eq(CarType.SEDAN), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(overlappingReservations);
        
        when(carService.getCarByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));

        assertThrows(IllegalStateException.class, () -> {
            reservationService.createReservation(
                    CarType.SEDAN, startDateTime, 3, testUser);
        });
        
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_SomeOverlappingReservations() {
        LocalDateTime startDateTime = futureDateTime;
        
        // Mock no overlapping reservations for user
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        // Mock 2 overlapping reservations, but we have 5 cars available
        User otherUser1 = new User("user1", "password", Role.USER);
        User otherUser2 = new User("user2", "password", Role.USER);
        List<Reservation> overlappingReservations = Arrays.asList(
                new Reservation(CarType.SEDAN, startDateTime, 3, "user1", otherUser1),
                new Reservation(CarType.SEDAN, startDateTime, 3, "user2", otherUser2)
        );
        
        when(reservationRepository.findOverlappingReservations(
                eq(CarType.SEDAN), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(overlappingReservations);
        
        when(carService.getCarByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));
        
        Reservation savedReservation = new Reservation(CarType.SEDAN, startDateTime, 3, testUser.getUsername(), testUser);
        savedReservation.setId(1L);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        Reservation result = reservationService.createReservation(
                CarType.SEDAN, startDateTime, 3, testUser);

        assertNotNull(result);
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_DateRangeAvailabilityCheck() {
        // Use relative dates to ensure they're always in the future
        LocalDateTime startDateTime = futureDateTime.plusDays(1); // Day 1
        LocalDateTime middleDay = startDateTime.plusDays(1); // Day 2 (the fully booked day)
        int numberOfDays = 3; // Day 1 to Day 4
        
        // Mock no overlapping reservations for user
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        // Mock reservations that make Day 2 fully booked (5 reservations for 5 cars)
        List<Reservation> overlappingReservations = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            User otherUser = new User("user" + i, "password", Role.USER);
            // All reservations cover Day 2 (middleDay)
            Reservation res = new Reservation(CarType.SEDAN, 
                    middleDay, 1, "user" + i, otherUser);
            overlappingReservations.add(res);
        }
        
        when(reservationRepository.findOverlappingReservations(
                eq(CarType.SEDAN), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(overlappingReservations);
        
        when(carService.getCarByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));

        // Should fail because Day 2 is fully booked
        assertThrows(IllegalStateException.class, () -> {
            reservationService.createReservation(
                    CarType.SEDAN, startDateTime, numberOfDays, testUser);
        });
    }

    @Test
    void testCreateReservation_CarTypeNotExists() {
        LocalDateTime startDateTime = futureDateTime;
        
        // Mock no overlapping reservations for user
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        when(carService.getCarByType(CarType.SEDAN)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.createReservation(
                    CarType.SEDAN, startDateTime, 3, testUser);
        });
    }

    @Test
    void testDeleteReservation_Success() {
        Reservation reservation = new Reservation(CarType.SEDAN, futureDateTime, 3, "John Doe", testUser);
        reservation.setId(1L);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        doNothing().when(reservationRepository).deleteById(1L);
        doNothing().when(carService).releaseCar(CarType.SEDAN);

        reservationService.deleteReservation(1L);

        verify(carService, times(1)).releaseCar(CarType.SEDAN);
        verify(reservationRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteReservationByUser_Success() {
        Reservation reservation = new Reservation(CarType.SEDAN, futureDateTime, 3, testUser.getUsername(), testUser);
        reservation.setId(1L);
        
        when(reservationRepository.findByIdAndUser(1L, testUser)).thenReturn(Optional.of(reservation));
        doNothing().when(reservationRepository).deleteById(1L);
        doNothing().when(carService).releaseCar(CarType.SEDAN);

        reservationService.deleteReservationByUser(1L, testUser);

        verify(carService, times(1)).releaseCar(CarType.SEDAN);
        verify(reservationRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteReservationByUser_NotFound() {
        when(reservationRepository.findByIdAndUser(1L, testUser)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.deleteReservationByUser(1L, testUser);
        });
        
        verify(carService, never()).releaseCar(any(CarType.class));
        verify(reservationRepository, never()).deleteById(anyLong());
    }

    @Test
    void testDeleteReservation_NotFound() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.deleteReservation(1L);
        });
        
        verify(carService, never()).releaseCar(any(CarType.class));
        verify(reservationRepository, never()).deleteById(anyLong());
    }

    @Test
    void testReservationEndDateTimeCalculation() {
        LocalDateTime startDateTime = futureDateTime;
        int numberOfDays = 5;
        
        // Mock no overlapping reservations for user
        when(reservationRepository.findOverlappingReservationsByUser(
                eq(testUser), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        when(reservationRepository.findOverlappingReservations(
                eq(CarType.SEDAN), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        
        when(carService.getCarByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));
        
        Reservation savedReservation = new Reservation(CarType.SEDAN, startDateTime, numberOfDays, testUser.getUsername(), testUser);
        savedReservation.setId(1L);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        Reservation result = reservationService.createReservation(
                CarType.SEDAN, startDateTime, numberOfDays, testUser);

        assertEquals(startDateTime.plusDays(numberOfDays), result.getEndDateTime());
    }
}
