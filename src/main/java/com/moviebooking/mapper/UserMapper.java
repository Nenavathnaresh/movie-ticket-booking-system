package com.moviebooking.mapper;

import com.moviebooking.domain.model.User;
import com.moviebooking.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user){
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
