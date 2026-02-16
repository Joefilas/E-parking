package com.example.eparking.controller.user;

import com.example.eparking.domain.user.User;
import com.example.eparking.domain.user.Vehicle;
import com.example.eparking.dto.vehicle.VehicleRequest;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.service.user.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

@WebMvcTest(VehicleController.class)
@ExtendWith(SpringExtension.class)
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VehicleService vehicleService;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final String testEmail = "driver@example.com";

    private User createUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail(testEmail);
        return user;
    }

    @Test
    @WithMockUser
    void getDriverVehicles_shouldReturnListOfVehicles() throws Exception {
        User user = createUser();
        Vehicle v1 = new Vehicle();
        v1.setRegistration("ABC123");
        Vehicle v2 = new Vehicle();
        v2.setRegistration("XYZ789");

        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(user));
        when(vehicleService.getDriverVehicles(user.getId())).thenReturn(List.of(v1, v2));

        mockMvc.perform(get("/vehicles")
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", testEmail))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].registration").value("ABC123"));
    }

    @Test
    @WithMockUser
    void addVehicle_shouldReturnCreatedVehicle() throws Exception {
        User user = createUser();
        VehicleRequest req = new VehicleRequest();
        req.setRegistration("NEW123");
        req.setMake("Renault");
        req.setModel("Scenic");

        Vehicle saved = new Vehicle();
        saved.setRegistration("NEW123");
        saved.setMake("Renault");
        saved.setModel("Scenic");

        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(user));
        when(vehicleService.addVehicle(any(VehicleRequest.class), eq(user))).thenReturn(saved);

        mockMvc.perform(post("/vehicles")
                        .with(csrf())
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", testEmail)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registration").value("NEW123"))
                .andExpect(jsonPath("$.make").value("Renault"))
                .andExpect(jsonPath("$.model").value("Scenic"));
    }
}
