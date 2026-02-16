package com.example.eparking.security;

import com.example.eparking.domain.user.User;
import com.example.eparking.repository.user.UserRepository;
import com.example.eparking.domain.enums.Role;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;

    Dotenv dotenv = Dotenv.load();
    String adminEmail = dotenv.get("ADMIN_EMAIL");

    public OAuth2LoginSuccessHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        User user = userRepository.findByEmail(email).orElseThrow();

        if (user.getPhoneNumber() == null && email.equals(adminEmail)) {
            user.setRole(Role.ADMIN);
            response.sendRedirect("http://localhost:3000/complete-profile-admin");
            return;
        }else if (user.getPhoneNumber() == null && user.getRole() == null){
            response.sendRedirect("http://localhost:3000/complete-profile");
            return;
        }

        if (user.getRole() == Role.DRIVER) {
            response.sendRedirect("http://localhost:3000/driver-dashboard");
        } else if (user.getRole() == Role.OWNER) {
            response.sendRedirect("http://localhost:3000/owner-dashboard");
        } else if (user.getRole() == Role.ADMIN){
            response.sendRedirect("http://localhost:3000/admin-dashboard");
        }else{
            response.sendRedirect("http://localhost:3000/unauthorized");
        }
    }
}

