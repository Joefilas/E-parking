package com.example.eparking.service.user;

import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import com.example.eparking.dto.vehicle.VehicleRequest;
import com.example.eparking.repository.user.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;

    @Autowired
    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<Vehicle> getDriverVehicles(Long userId) {
        return vehicleRepository.findByUserId(userId);
    }

    public Vehicle addVehicle(VehicleRequest request, User driver) {

        String registration = request.getRegistration();
        String make = request.getMake();
        String model = request.getModel();

        Vehicle vehicle = new Vehicle(
                driver,
                registration,
                make,
                model
        );

        return vehicleRepository.save(vehicle);
    }
}
