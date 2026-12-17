package com.fitwiz.userservice.service;

import com.fitwiz.userservice.dto.RegisterRequestDto;
import com.fitwiz.userservice.dto.UserResponseDto;
import com.fitwiz.userservice.exception.EmailAlreadyExistsException;
import com.fitwiz.userservice.exception.UserNotFoundException;
import com.fitwiz.userservice.mapper.UserResponseDtoMapper;
import com.fitwiz.userservice.model.User;
import com.fitwiz.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final UserResponseDtoMapper userResponseDtoMapper;

    public UserService(UserResponseDtoMapper userResponseDtoMapper, UserRepository userRepository) {
        this.userResponseDtoMapper = userResponseDtoMapper;
        this.userRepository = userRepository;
    }

    public UserResponseDto getUserProfile(Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return userResponseDtoMapper.toUserResponseDto(user);
    }

    public UserResponseDto getUserProfileByKeycloakId(String keycloakId) {
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException(keycloakId));
        return userResponseDtoMapper.toUserResponseDto(user);
    }

    /** Creates or refreshes the local profile linked to an authenticated Keycloak identity. */
    @Transactional
    public UserResponseDto register(RegisterRequestDto registerRequestDto) {
        String keycloakId = registerRequestDto.getKeycloakId();
        String email = registerRequestDto.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByKeycloakId(keycloakId).orElse(null);
        User emailOwner = userRepository.findByEmailIgnoreCase(email).orElse(null);

        if (emailOwner != null && emailOwner != user) {
            if (emailOwner.getKeycloakId() != null) {
                // An email already linked to another Keycloak identity must not be claimed.
                if (!Objects.equals(emailOwner.getKeycloakId(), keycloakId)) {
                    throw new EmailAlreadyExistsException(email);
                }
            } else if (user == null) {
                // Claim a legacy local account that has no Keycloak identity yet.
                user = emailOwner;
            } else {
                // Avoid creating two local profiles with the same email.
                throw new EmailAlreadyExistsException(email);
            }
        }

        if (user == null) {
            user = new User();
        }

        user.setKeycloakId(keycloakId);
        user.setEmail(email);
        user.setFirstName(registerRequestDto.getFirstName().trim());
        user.setLastName(registerRequestDto.getLastName());
        User savedUser = userRepository.save(user);
        return userResponseDtoMapper.toUserResponseDto(savedUser);
    }

    public Boolean validateUser(Long userId) {
        return userRepository.existsById(userId);
    }
}
