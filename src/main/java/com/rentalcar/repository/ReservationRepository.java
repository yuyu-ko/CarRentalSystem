package com.rentalcar.repository;

import com.rentalcar.model.CarType;
import com.rentalcar.model.Reservation;
import com.rentalcar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByUser(User user);
    
    Optional<Reservation> findByIdAndUser(Long id, User user);
    
    @Query("SELECT r FROM Reservation r WHERE r.carType = :carType " +
           "AND ((r.startDateTime <= :startDateTime AND r.endDateTime > :startDateTime) OR " +
           "(r.startDateTime < :endDateTime AND r.endDateTime >= :endDateTime) OR " +
           "(r.startDateTime >= :startDateTime AND r.endDateTime <= :endDateTime))")
    List<Reservation> findOverlappingReservations(
            @Param("carType") CarType carType,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );
    
    @Query("SELECT r FROM Reservation r WHERE r.user = :user " +
           "AND ((r.startDateTime <= :startDateTime AND r.endDateTime > :startDateTime) OR " +
           "(r.startDateTime < :endDateTime AND r.endDateTime >= :endDateTime) OR " +
           "(r.startDateTime >= :startDateTime AND r.endDateTime <= :endDateTime))")
    List<Reservation> findOverlappingReservationsByUser(
            @Param("user") User user,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );
}
