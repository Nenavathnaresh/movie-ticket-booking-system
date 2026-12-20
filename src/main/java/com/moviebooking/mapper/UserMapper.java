package com.moviebooking.mapper;

import com.moviebooking.domain.model.User;
import com.moviebooking.dto.UserResponse;
import com.moviebooking.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(UserEntity user){
        if (user == null){
            throw new IllegalArgumentException("User cannot be null");
        }
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber()
        );
    }
}
