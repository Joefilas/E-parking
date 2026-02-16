package com.example.eparking.service.user;

import com.example.eparking.domain.enums.Role;
import com.example.eparking.domain.user.User;
import com.example.eparking.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import io.github.cdimascio.dotenv.Dotenv;


@Service
public class UserService {

    private final UserRepository userRepository;

    Dotenv dotenv = Dotenv.load();
    String adminEmail = dotenv.get("ADMIN_EMAIL");


    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void updateProfile(String email, String phone, String role) {
        User user = userRepository.findByEmail(email).orElseThrow();
        user.setPhoneNumber(phone);
        if (email.equals(adminEmail)){
            user.setRole(Role.ADMIN);
        }else{
            user.setRole(Role.valueOf(role.toUpperCase()));
        }
        userRepository.save(user);


        // Refresh the user's Authentication object after profile update
        Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
        if (currentAuth != null) {
            // Create a new Authentication object with updated authorities to enable role based access
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                    currentAuth.getPrincipal(),
                    currentAuth.getCredentials(),
                    authorities
            );
            // Update the SecurityContext with the new Authentication
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }
    }

    public Map<String, Object> getCurrentUserInfo(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new RuntimeException("User not found")
        );

        Map<String, Object> dto = new HashMap<>();
        dto.put("email", user.getEmail());
        dto.put("fullName", user.getFullName());
        dto.put("role", user.getRole().name());

        return dto;
    }

}
