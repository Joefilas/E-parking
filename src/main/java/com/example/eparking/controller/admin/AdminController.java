package com.example.eparking.controller.admin;

import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.service.admin.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Endpoint to approve a car park
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/carparks/approve/{carParkId}")
    public ResponseEntity<CarPark> approveCarPark(@PathVariable Long carParkId) {
            CarPark carPark = adminService.approveCarPark(carParkId);
            return ResponseEntity.ok(carPark);
    }

    // Endpoint to reject a car park
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/carparks/reject/{carParkId}")
    public ResponseEntity<CarPark> rejectCarPark(@PathVariable Long carParkId) {
        CarPark carPark = adminService.rejectCarPark(carParkId);
        return ResponseEntity.ok(carPark);
    }
}
