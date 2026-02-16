package com.example.eparking.controller.user;


import com.example.eparking.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/profile")
    public ResponseEntity<String> updateProfile(@AuthenticationPrincipal OAuth2User principal,
                                                @RequestBody Map<String, String> formData) {
        userService.updateProfile(principal.getAttribute("email"),
                formData.get("phoneNumber"),
                formData.get("role"));
        return ResponseEntity.ok("Profile updated successfully");
    }

    @GetMapping("/whoami")
    public ResponseEntity<?> whoAmI(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }

        String email = principal.getAttribute("email");
        Map<String, Object> userInfo = userService.getCurrentUserInfo(email);
        return ResponseEntity.ok(userInfo);
    }



}

