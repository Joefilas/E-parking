package com.example.eparking.controller.paypal;

import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.repository.parking.CarParkRepository;
import com.example.eparking.service.paypal.PayPalService;
import com.paypal.orders.Order;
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

import java.io.IOException;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(PayPalController.class)
@ExtendWith(SpringExtension.class)
class PayPalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PayPalService payPalService;

    @MockBean
    private CarParkRepository carParkRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final String endpointCreate = "/api/paypal/create-order";
    private final String endpointCapture = "/api/paypal/capture-order";

    @Test
    @WithMockUser
    void createOrder_shouldReturnOrderId_whenSuccess() throws Exception {
        CarPark cp = new CarPark();
        cp.setId(1L);
        cp.setPaypalEmail("merchant@example.com");

        Order mockOrder = new Order();
        mockOrder.id("ORDER123");

        when(carParkRepository.findById(1L)).thenReturn(Optional.of(cp));
        when(payPalService.createOrder(20.0, "merchant@example.com")).thenReturn(mockOrder);

        mockMvc.perform(post(endpointCreate)
                        .with(csrf())
                        .param("total", "20.0")
                        .param("carParkId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderID").value("ORDER123"));
    }

    @Test
    @WithMockUser
    void createOrder_shouldReturn500_whenIOExceptionThrown() throws Exception {
        CarPark cp = new CarPark();
        cp.setId(1L);
        cp.setPaypalEmail("merchant@example.com");

        when(carParkRepository.findById(1L)).thenReturn(Optional.of(cp));
        when(payPalService.createOrder(anyDouble(), anyString())).thenThrow(IOException.class);

        mockMvc.perform(post(endpointCreate)
                        .with(csrf())
                        .param("total", "20.0")
                        .param("carParkId", "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser
    void captureOrder_shouldReturnCompleted_whenStatusIsCompleted() throws Exception {
        Order mockOrder = new Order();
        mockOrder.status("COMPLETED");

        when(payPalService.captureOrder("ORDER123")).thenReturn(mockOrder);

        mockMvc.perform(post(endpointCapture)
                        .with(csrf())
                        .param("orderID", "ORDER123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @WithMockUser
    void captureOrder_shouldReturn500_whenStatusIsNotCompleted() throws Exception {
        Order mockOrder = new Order();
        mockOrder.status("FAILED");

        when(payPalService.captureOrder("ORDER123")).thenReturn(mockOrder);

        mockMvc.perform(post(endpointCapture)
                        .with(csrf())
                        .param("orderID", "ORDER123"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser
    void captureOrder_shouldReturn500_whenIOExceptionOccurs() throws Exception {
        when(payPalService.captureOrder("ORDER123")).thenThrow(IOException.class);

        mockMvc.perform(post(endpointCapture)
                        .with(csrf())
                        .param("orderID", "ORDER123"))
                .andExpect(status().isInternalServerError());
    }
}
