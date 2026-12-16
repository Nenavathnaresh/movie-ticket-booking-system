package com.moviebooking.service;

import com.moviebooking.domain.model.User;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        if (userRepository == null){
            throw new IllegalArgumentException("User Repository can't be null");
        }
        this.userRepository = userRepository;
    }

    public User registerUser(User user){
        if (user == null){
            throw new IllegalArgumentException("User can not be null");
        }
        boolean userAlreadyExist = userRepository.findByEmail(user.getEmail()).isPresent();
        if (userAlreadyExist){
            throw new IllegalStateException("User already exists");
        }
        userRepository.save(user);
        return user;
    }
    public User getUserById(UUID userId){
        if (userId == null){
            throw new IllegalArgumentException("User ID can't be null");
        }
        return userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException(("User not found with ID " + userId)));
    }

    public User getUserByEmail(String email){
        if (email == null || email.isBlank()){
            throw new IllegalArgumentException("Email can't be null or blank");
        }
        return userRepository.findByEmail(email).orElseThrow(()-> new ResourceNotFoundException("User not found with email " + email));
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }
}
