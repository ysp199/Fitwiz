package com.fitwiz.userservice.controller;

import com.fitwiz.userservice.dto.RegisterRequestDto;
import com.fitwiz.userservice.dto.UserResponseDto;
import com.fitwiz.userservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/internal/users")
public class UserSyncController {
    private final UserService userService;

    public UserSyncController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/sync")
    public ResponseEntity<UserResponseDto> syncFromKeycloak(@AuthenticationPrincipal Jwt jwt) {
        RegisterRequestDto requestDto = new RegisterRequestDto();
        requestDto.setKeycloakId(jwt.getSubject());
        requestDto.setEmail(jwt.getClaimAsString("email"));
        String firstName = jwt.getClaimAsString("given_name");
        if (!StringUtils.hasText(firstName)) {
            firstName = jwt.getClaimAsString("preferred_username");
        }
        if (!StringUtils.hasText(firstName)) {
            firstName = requestDto.getEmail();
        }
        requestDto.setFirstName(firstName);
        requestDto.setLastName(jwt.getClaimAsString("family_name"));

        if (!StringUtils.hasText(requestDto.getKeycloakId())
                || !StringUtils.hasText(requestDto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The access token must contain sub and email claims");
        }

        return ResponseEntity.ok(userService.register(requestDto));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> currentUser(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.getUserProfileByKeycloakId(jwt.getSubject()));
    }

    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.validateUser(userId));
    }
}
