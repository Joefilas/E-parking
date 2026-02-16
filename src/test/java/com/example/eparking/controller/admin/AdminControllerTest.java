package com.example.eparking.controller.admin;

import com.example.eparking.domain.enums.CarParkStatus;
import com.example.eparking.domain.parking.CarPark;
import com.example.eparking.service.admin.AdminService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@EnableMethodSecurity(prePostEnabled = true)
@WebMvcTest(controllers = AdminController.class)
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        AdminControllerTest.TestApp.class,
        AdminControllerTest.TestSecurityConfig.class
})
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @Configuration
    static class TestSecurityConfig {
        @Bean
        public MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
            return new DefaultMethodSecurityExpressionHandler();
        }
    }

    @Configuration
    @ComponentScan(basePackages = "com.example.eparking.controller.admin")
    static class TestApp {
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void approveCarPark_shouldReturnApprovedCarPark() throws Exception {
        CarPark approved = new CarPark();
        approved.setId(1L);
        approved.setStatus(CarParkStatus.APPROVED);

        when(adminService.approveCarPark(1L)).thenReturn(approved);

        mockMvc.perform(MockMvcRequestBuilders.put("/admin/carparks/approve/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rejectCarPark_shouldReturnRejectedCarPark() throws Exception {
        CarPark rejected = new CarPark();
        rejected.setId(2L);
        rejected.setStatus(CarParkStatus.REJECTED);

        when(adminService.rejectCarPark(2L)).thenReturn(rejected);

        mockMvc.perform(MockMvcRequestBuilders.put("/admin/carparks/reject/2")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    @WithMockUser(roles = "DRIVER")
    void approveCarPark_shouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/admin/carparks/approve/1")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
