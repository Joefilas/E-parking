package com.example.eparking.controller.user;

import com.example.eparking.service.user.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

@WebMvcTest(UserController.class)
@ExtendWith(SpringExtension.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private final String testEmail = "user@example.com";

    @Test
    @WithMockUser
    void updateProfile_shouldReturnSuccessMessage() throws Exception {
        Map<String, String> formData = Map.of(
                "phoneNumber", "07712345678",
                "role", "driver"
        );

        mockMvc.perform(post("/users/profile")
                        .with(csrf())
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", testEmail)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(formData)))
                .andExpect(status().isOk())
                .andExpect(content().string("Profile updated successfully"));

        verify(userService).updateProfile(testEmail, "07712345678", "driver");
    }

    @Test
    @WithMockUser
    void whoAmI_shouldReturnUserInfo() throws Exception {
        Map<String, Object> userInfo = Map.of(
                "email", testEmail,
                "fullName", "Test User",
                "role", "DRIVER"
        );

        when(userService.getCurrentUserInfo(testEmail)).thenReturn(userInfo);

        mockMvc.perform(get("/users/whoami")
                        .with(oauth2Login().attributes(attrs -> attrs.put("email", testEmail))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(testEmail))
                .andExpect(jsonPath("$.role").value("DRIVER"));
    }

    @Test
    void whoAmI_shouldRedirectToOAuth2_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/users/whoami"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", containsString("/oauth2/authorization")));
    }
}
