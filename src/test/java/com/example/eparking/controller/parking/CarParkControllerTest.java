package com.example.eparking.controller.parking;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.domain.user.User;
import com.example.eparking.dto.carpark.UpdateCarParkRequest;
import com.example.eparking.dto.recommendation.RecommendRequest;
import com.example.eparking.dto.reservation.ReservationPreview;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.service.parking.CarParkService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

@WebMvcTest(CarParkController.class)
@ExtendWith(SpringExtension.class)
class CarParkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarParkService carParkService;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getAllCarParks_shouldReturnOkWithList() throws Exception {
        when(carParkService.getAllCarParks()).thenReturn(List.of(new CarPark(), new CarPark()));

        mockMvc.perform(MockMvcRequestBuilders.get("/carparks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    void getApprovedCarParks_shouldReturnApprovedOnly() throws Exception {
        CarPark approved = new CarPark();
        approved.setStatus(CarParkStatus.APPROVED);
        when(carParkService.getAllApprovedCarParks()).thenReturn(List.of(approved));

        mockMvc.perform(MockMvcRequestBuilders.get("/carparks/approved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("APPROVED"));
    }

    @Test
    void addCarPark_shouldCreateNewCarPark() throws Exception {
        CarPark carPark = new CarPark();
        carPark.setName("Test Park");

        when(carParkService.addCarPark(any(), eq("user@example.com"))).thenReturn(carPark);

        mockMvc.perform(MockMvcRequestBuilders.post("/carparks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carPark))
                        .with(csrf())
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", "user@example.com"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Park"));
    }

    @Test
    void updateCarPark_shouldUpdateFields() throws Exception {
        UpdateCarParkRequest req = new UpdateCarParkRequest();
        req.setRate(3.5);

        CarPark updated = new CarPark();
        updated.setId(1L);
        updated.setRate(3.5);

        when(carParkService.updateCarPark(eq(1L), any(), eq("user@example.com"))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.patch("/carparks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req))
                        .with(csrf())
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", "user@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rate").value(3.5));
    }

    @Test
    void previewReservation_shouldReturnPreviewDTO() throws Exception {
        RecommendRequest req = new RecommendRequest();
        req.setHours(2);
        req.setDestLat(51.5);
        req.setDestLng(0.1);
        req.setMaxRadius(10000);

        ReservationPreview preview = new ReservationPreview();
        preview.setCarParkId(1L);
        preview.setRate(2.5);

        when(carParkService.previewReservation(eq("driver@example.com"), any())).thenReturn(preview);

        mockMvc.perform(MockMvcRequestBuilders.post("/carparks/preview-reservation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req))
                        .with(csrf())
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", "driver@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carParkId").value(1))
                .andExpect(jsonPath("$.rate").value(2.5));
    }
}
