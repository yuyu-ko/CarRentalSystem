package com.rentalcar.repository;

import com.rentalcar.model.Car;
import com.rentalcar.model.CarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    Optional<Car> findByType(CarType type);
}
