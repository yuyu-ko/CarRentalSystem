package com.rentalcar.service;

import com.rentalcar.model.Car;
import com.rentalcar.model.CarType;
import com.rentalcar.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    private Car sedanCar;
    private Car suvCar;
    private Car vanCar;

    @BeforeEach
    void setUp() {
        sedanCar = new Car(CarType.SEDAN, 5);
        sedanCar.setId(1L);
        
        suvCar = new Car(CarType.SUV, 3);
        suvCar.setId(2L);
        
        vanCar = new Car(CarType.VAN, 2);
        vanCar.setId(3L);
    }

    @Test
    void testGetAllCars() {
        List<Car> cars = Arrays.asList(sedanCar, suvCar, vanCar);
        when(carRepository.findAll()).thenReturn(cars);

        List<Car> result = carService.getAllCars();

        assertEquals(3, result.size());
        verify(carRepository, times(1)).findAll();
    }

    @Test
    void testGetCarByType() {
        when(carRepository.findByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));

        Optional<Car> result = carService.getCarByType(CarType.SEDAN);

        assertTrue(result.isPresent());
        assertEquals(CarType.SEDAN, result.get().getType());
        verify(carRepository, times(1)).findByType(CarType.SEDAN);
    }

    @Test
    void testCreateOrUpdateCar_NewCar() {
        when(carRepository.findByType(CarType.SEDAN)).thenReturn(Optional.empty());
        when(carRepository.save(any(Car.class))).thenReturn(sedanCar);

        Car result = carService.createOrUpdateCar(CarType.SEDAN, 5);

        assertNotNull(result);
        assertEquals(CarType.SEDAN, result.getType());
        assertEquals(5, result.getTotalCount());
        assertEquals(5, result.getAvailableCount());
        verify(carRepository, times(1)).save(any(Car.class));
    }

    @Test
    void testCreateOrUpdateCar_ExistingCar() {
        sedanCar.setAvailableCount(3);
        when(carRepository.findByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));
        when(carRepository.save(any(Car.class))).thenReturn(sedanCar);

        Car result = carService.createOrUpdateCar(CarType.SEDAN, 7);

        assertEquals(7, result.getTotalCount());
        assertEquals(5, result.getAvailableCount()); // 3 + (7-5) = 5
        verify(carRepository, times(1)).save(sedanCar);
    }

    @Test
    void testReleaseCar_Success() {
        sedanCar.setAvailableCount(2);
        sedanCar.setTotalCount(5);
        when(carRepository.findByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));
        when(carRepository.save(any(Car.class))).thenReturn(sedanCar);

        carService.releaseCar(CarType.SEDAN);

        assertEquals(3, sedanCar.getAvailableCount());
        verify(carRepository, times(1)).save(sedanCar);
    }

    @Test
    void testReleaseCar_AlreadyAtMax() {
        sedanCar.setAvailableCount(5);
        sedanCar.setTotalCount(5);
        when(carRepository.findByType(CarType.SEDAN)).thenReturn(Optional.of(sedanCar));

        carService.releaseCar(CarType.SEDAN);

        assertEquals(5, sedanCar.getAvailableCount());
        verify(carRepository, never()).save(any(Car.class));
    }

}
