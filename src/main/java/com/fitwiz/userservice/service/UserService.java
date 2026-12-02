package com.fitwiz.userservice.service;

import com.fitwiz.userservice.dto.RegisterRequestDto;
import com.fitwiz.userservice.dto.UserResponseDto;
import com.fitwiz.userservice.mapper.UserResponseDtoMapper;
import com.fitwiz.userservice.model.User;
import com.fitwiz.userservice.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {

    private UserRepository userRepository;

    private UserResponseDtoMapper userResponseDtoMapper;

    public UserService(UserResponseDtoMapper userResponseDtoMapper, UserRepository userRepository) {
        this.userResponseDtoMapper = userResponseDtoMapper;
        this.userRepository = userRepository;
    }

    public UserResponseDto getUserProfile(Long userId){

    }

    public UserResponseDto register(@Valid RegisterRequestDto registerRequestDto) {
        User user = new User();
        user.setEmail(registerRequestDto.getEmail());
        user.setFirstName(registerRequestDto.getFirstName());
        user.setLastName(registerRequestDto.getLastName());
        user.setPassword(registerRequestDto.getPassword());

        User savedUser = userRepository.save(user);
        return userResponseDtoMapper.toUserResponseDto(savedUser);
    }
}
