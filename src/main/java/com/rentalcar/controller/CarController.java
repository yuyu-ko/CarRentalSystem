package com.rentalcar.controller;

import com.rentalcar.model.Car;
import com.rentalcar.model.CarType;
import com.rentalcar.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@CrossOrigin(origins = "http://localhost:3000")
public class CarController {
    
    private final CarService carService;

    @Autowired
    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public ResponseEntity<List<Car>> getAllCars() {
        List<Car> cars = carService.getAllCars();
        return ResponseEntity.ok(cars);
    }

    @GetMapping("/{type}")
    public ResponseEntity<Car> getCarByType(@PathVariable CarType type) {
        return carService.getCarByType(type)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Car> createOrUpdateCar(@RequestBody CarRequest request) {
        Car car = carService.createOrUpdateCar(request.getType(), request.getTotalCount());
        return ResponseEntity.status(HttpStatus.CREATED).body(car);
    }

    public static class CarRequest {
        private CarType type;
        private Integer totalCount;

        public CarType getType() {
            return type;
        }

        public void setType(CarType type) {
            this.type = type;
        }

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }
    }
}
