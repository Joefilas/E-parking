package com.example.eparking.controller.parking;

import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.user.User;
import com.example.eparking.dto.carpark.UpdateCarParkRequest;
import com.example.eparking.dto.recommendation.RecommendRequest;
import com.example.eparking.dto.reservation.ReservationPreview;
import com.example.eparking.service.parking.CarParkService;
import com.example.eparking.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/carparks")
public class CarParkController {

    private final CarParkService carParkService;
    private final UserRepository userRepository;

    @Autowired
    public CarParkController(CarParkService carParkService, UserRepository userRepository) {
        this.carParkService = carParkService;
        this.userRepository = userRepository;
    }

    // Get all car parks for the logged-in owner
    @GetMapping("/owner")
    public ResponseEntity<List<CarPark>> getOwnerCarParks(@AuthenticationPrincipal OAuth2User principal) {
        // Get the authenticated user's email
        String username = principal.getAttribute("email");

        User owner = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<CarPark> carParks = carParkService.getOwnerCarParks(owner.getId());
        return ResponseEntity.ok(carParks);
    }

    @GetMapping
    public ResponseEntity<List<CarPark>> getAllCarParks() {
        List<CarPark> carParks = carParkService.getAllCarParks();
        return ResponseEntity.ok(carParks);
    }

    @GetMapping("/approved")
    public ResponseEntity<List<CarPark>> getApprovedCarParks() {
        List<CarPark> carParks = carParkService.getAllApprovedCarParks();
        return ResponseEntity.ok(carParks);
    }

    // Add a new car park for the owner
    @PostMapping
    public ResponseEntity<CarPark> addCarPark(@RequestBody CarPark carPark, @AuthenticationPrincipal OAuth2User principal) {
        String username = principal.getAttribute("email");

        CarPark savedCarPark = carParkService.addCarPark(carPark, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCarPark);
    }

    @PatchMapping("/{carParkId}")
    public ResponseEntity<CarPark> updateCarPark(
            @PathVariable Long carParkId,
            @RequestBody UpdateCarParkRequest request,
            @AuthenticationPrincipal OAuth2User principal
    ){
        String email = principal.getAttribute("email");

        CarPark updatedCarPark = carParkService.updateCarPark(carParkId, request, email);
        return ResponseEntity.ok(updatedCarPark);
    }


    @PostMapping("/preview-reservation")
    public ReservationPreview previewReservation(@AuthenticationPrincipal OAuth2User user, @RequestBody RecommendRequest req) {
        String email = user.getAttribute("email");
        return carParkService.previewReservation(email, req);
    }

}
