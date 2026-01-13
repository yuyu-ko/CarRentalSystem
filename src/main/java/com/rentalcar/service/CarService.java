package com.rentalcar.service;

import com.rentalcar.model.Car;
import com.rentalcar.model.CarType;
import com.rentalcar.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CarService {
    
    private final CarRepository carRepository;

    @Autowired
    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public Optional<Car> getCarByType(CarType type) {
        return carRepository.findByType(type);
    }

    public Car createOrUpdateCar(CarType type, Integer totalCount) {
        Optional<Car> existingCar = carRepository.findByType(type);
        if (existingCar.isPresent()) {
            Car car = existingCar.get();
            int difference = totalCount - car.getTotalCount();
            car.setTotalCount(totalCount);
            car.setAvailableCount(car.getAvailableCount() + difference);
            return carRepository.save(car);
        } else {
            Car newCar = new Car(type, totalCount);
            return carRepository.save(newCar);
        }
    }

    public void releaseCar(CarType type) {
        Optional<Car> carOpt = carRepository.findByType(type);
        if (carOpt.isPresent()) {
            Car car = carOpt.get();
            if (car.getAvailableCount() < car.getTotalCount()) {
                car.incrementAvailable();
                carRepository.save(car);
            }
        }
    }

}
