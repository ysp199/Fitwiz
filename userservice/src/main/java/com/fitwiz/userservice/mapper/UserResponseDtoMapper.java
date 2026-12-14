package com.fitwiz.userservice.mapper;

import com.fitwiz.userservice.dto.UserResponseDto;
import com.fitwiz.userservice.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserResponseDtoMapper {
    public UserResponseDto toUserResponseDto(User user){
        return new UserResponseDto(user.getId(),
                                   user.getKeycloakId(),
                                   user.getEmail(),
                                    user.getFirstName(),
                                    user.getLastName(),
                                    user.getCreatedAt(),
                                    user.getUpdatedAt());
    }
}
