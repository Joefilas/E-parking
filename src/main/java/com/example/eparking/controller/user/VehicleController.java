package com.example.eparking.controller.user;

import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import com.example.eparking.dto.vehicle.VehicleRequest;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.service.user.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;
    private final UserRepository userRepository;


    @Autowired
    public VehicleController(VehicleService vehicleService, UserRepository userRepository) {
        this.vehicleService = vehicleService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Vehicle>> getDriverVehicles(@AuthenticationPrincipal OAuth2User principal) {
        // Get the authenticated user's email
        String email = principal.getAttribute("email");

        User driver = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Vehicle> vehicles = vehicleService.getDriverVehicles(driver.getId());
        return ResponseEntity.ok(vehicles);
    }

    @PostMapping
    public ResponseEntity<Vehicle> addVehicle(@RequestBody VehicleRequest request, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User driver = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        Vehicle vehicle = vehicleService.addVehicle(request, driver);
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
    }
}
