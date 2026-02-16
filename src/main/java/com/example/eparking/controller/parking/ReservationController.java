package com.example.eparking.controller.parking;

import com.example.eparking.domain.parking.Reservation;
import com.example.eparking.domain.user.User;
import com.example.eparking.dto.reservation.ReservationDTO;
import com.example.eparking.dto.reservation.ReservationRequest;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.service.parking.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    private final UserRepository userRepository;

    @Autowired
    public ReservationController(ReservationService reservationService, UserRepository userRepository) {
        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    // Create a booking
    @PostMapping
    public ResponseEntity<Reservation> book(@RequestBody ReservationRequest request, @AuthenticationPrincipal OAuth2User principal) {

        String email = principal.getAttribute("email");
        User driver = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        Reservation reservation = reservationService.book(request, driver);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    // Get all reservations for the logged-in owner
    @GetMapping
    public List<ReservationDTO> getDriverReservations(@AuthenticationPrincipal OAuth2User principal) {
        // Get the authenticated user's email
        String email = principal.getAttribute("email");

        User driver = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Reservation> reservations = reservationService.getDriverReservations(driver.getId());

        return reservations.stream()
                .map(r -> new ReservationDTO(
                        r.getId(),
                        r.getStartTime(),
                        r.getEndTime(),
                        r.getStatus(),
                        r.getCarPark().getName(),
                        r.getVehicle().getRegistration()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/carpark/{carParkId}")
    public List<ReservationDTO> getCarParkReservations(@PathVariable Long carParkId, @AuthenticationPrincipal OAuth2User principal) {

        String email = principal.getAttribute("email");
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        List<Reservation> reservations = reservationService.getCarParkReservations(owner.getId(), carParkId);

        return reservations.stream()
                .map(r -> new ReservationDTO(
                        r.getId(),
                        r.getStartTime(),
                        r.getEndTime(),
                        r.getStatus(),
                        r.getCarPark().getName(),
                        r.getVehicle().getRegistration()
                ))
                .collect(Collectors.toList());
    }

}