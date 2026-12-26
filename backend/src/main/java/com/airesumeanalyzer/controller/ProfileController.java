package com.airesumeanalyzer.controller;

import com.airesumeanalyzer.dto.AuthDtos.UserProfileDto;
import com.airesumeanalyzer.entity.User;
import com.airesumeanalyzer.repository.UserRepository;
import com.airesumeanalyzer.service.AuthService;
import com.airesumeanalyzer.util.UserPrincipalUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserPrincipalUtil userPrincipalUtil;
    private final UserRepository userRepository;
    private final AuthService authService;

    public ProfileController(UserPrincipalUtil userPrincipalUtil,
                             UserRepository userRepository,
                             AuthService authService) {
        this.userPrincipalUtil = userPrincipalUtil;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<UserProfileDto> getProfile() {
        return ResponseEntity.ok(authService.toProfileDto(userPrincipalUtil.getCurrentUser()));
    }

    @PutMapping
    public ResponseEntity<UserProfileDto> updateProfile(@RequestBody UserProfileDto request) {
        User user = userPrincipalUtil.getCurrentUser();
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        user.setIndustryPreference(request.getIndustryPreference());
        user.setTargetRole(request.getTargetRole());
        user.setPhone(request.getPhone());
        user.setLocation(request.getLocation());
        user.setProfessionalBio(request.getProfessionalBio());
        user = userRepository.save(user);
        return ResponseEntity.ok(authService.toProfileDto(user));
    }
}
