package com.rentalcar.config;

import com.rentalcar.model.Car;
import com.rentalcar.model.CarType;
import com.rentalcar.model.Role;
import com.rentalcar.model.User;
import com.rentalcar.repository.CarRepository;
import com.rentalcar.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(CarRepository carRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Initialize cars if they don't exist
        if (carRepository.findByType(CarType.SEDAN).isEmpty()) {
            carRepository.save(new Car(CarType.SEDAN, 5));
        }
        if (carRepository.findByType(CarType.SUV).isEmpty()) {
            carRepository.save(new Car(CarType.SUV, 3));
        }
        if (carRepository.findByType(CarType.VAN).isEmpty()) {
            carRepository.save(new Car(CarType.VAN, 2));
        }
        
        // Initialize admin user if it doesn't exist
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User("admin", passwordEncoder.encode("admin"), Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
