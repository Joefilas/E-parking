package com.example.eparking.controller.parking;

import com.example.eparking.domain.enums.ReservationStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.parking.Reservation;
import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import com.example.eparking.dto.reservation.ReservationRequest;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.service.parking.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(ReservationController.class)
@ExtendWith(SpringExtension.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final String testEmail = "driver@example.com";

    @BeforeEach
    void setupSecurityContext() {
        StubOAuth2User principal = new StubOAuth2User(testEmail);
        var auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private User createUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail(testEmail);
        return user;
    }

    @Test
    void book_shouldReturnCreatedReservation() throws Exception {
        ReservationRequest req = new ReservationRequest();
        req.setCarParkId(1L);
        req.setVehicleId(1L);
        req.setStartTime(LocalDateTime.now().plusHours(1));
        req.setHours(2);
        req.setDisabled(false);

        Reservation reservation = new Reservation();
        reservation.setId(42L);

        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(createUser()));
        when(reservationService.book(any(), any())).thenReturn(reservation);

        mockMvc.perform(MockMvcRequestBuilders.post("/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req))
                        .principal(new StubOAuth2User(testEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42));
    }

    @Test
    void getDriverReservations_shouldReturnDTOList() throws Exception {
        User user = createUser();

        Reservation r = new Reservation();
        r.setId(1L);
        r.setStartTime(LocalDateTime.now());
        r.setEndTime(LocalDateTime.now().plusHours(1));
        r.setStatus(ReservationStatus.CONFIRMED);

        CarPark cp = new CarPark();
        cp.setName("Test Park");
        r.setCarPark(cp);

        Vehicle v = new Vehicle();
        v.setRegistration("ABC123");
        r.setVehicle(v);

        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(user));
        when(reservationService.getDriverReservations(user.getId())).thenReturn(List.of(r));

        mockMvc.perform(MockMvcRequestBuilders.get("/reservations")
                        .principal(new StubOAuth2User(testEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].carParkName").value("Test Park"))
                .andExpect(jsonPath("$[0].vehicleRegistration").value("ABC123"));
    }

    @Test
    void getCarParkReservations_shouldReturnDTOListForOwner() throws Exception {
        User owner = createUser();
        Long carParkId = 55L;

        Reservation r = new Reservation();
        r.setId(2L);
        r.setStartTime(LocalDateTime.now());
        r.setEndTime(LocalDateTime.now().plusHours(1));
        r.setStatus(ReservationStatus.CONFIRMED);

        CarPark cp = new CarPark();
        cp.setName("Main Lot");
        r.setCarPark(cp);

        Vehicle v = new Vehicle();
        v.setRegistration("XYZ999");
        r.setVehicle(v);

        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(owner));
        when(reservationService.getCarParkReservations(owner.getId(), carParkId)).thenReturn(List.of(r));

        mockMvc.perform(MockMvcRequestBuilders.get("/reservations/carpark/" + carParkId)
                        .principal(new StubOAuth2User(testEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].carParkName").value("Main Lot"))
                .andExpect(jsonPath("$[0].vehicleRegistration").value("XYZ999"));
    }

    static class StubOAuth2User implements OAuth2User, Principal {
        private final String email;

        StubOAuth2User(String email) {
            this.email = email;
        }

        @Override
        public Map<String, Object> getAttributes() {
            return Map.of("email", email);
        }

        @Override
        public Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
            return List.of();
        }

        @Override
        public String getName() {
            return email;
        }
    }
}
