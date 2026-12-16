package com.moviebooking.repository;

import com.moviebooking.domain.model.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepository {
    private final List<User> users = new ArrayList<>();

    public void save(User user){
        if (user == null){
            throw new IllegalArgumentException("User can't be null");
        }
        boolean alreadyExists = users.stream().anyMatch(existingUser -> existingUser.getId().equals(user.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("User already exists");
        }
        boolean emailAlreadyExists = users.stream()
                .anyMatch(existingUser ->
                        existingUser.getEmail().equalsIgnoreCase(user.getEmail()));

        if (emailAlreadyExists) {
            throw new IllegalStateException("Email already registered");
        }
        users.add(user);
    }

    public Optional<User> findById(UUID userId){
        if (userId == null){
            throw new IllegalArgumentException("User ID can't be null");
        }
        return users.stream().filter(user -> user.getId().equals(userId)).findFirst();
    }
    public Optional<User> findByEmail(String email){
        if (email == null || email.isBlank()){
            throw new IllegalArgumentException("Email can't be null or blank");
        }
        return users.stream().filter(user -> user.getEmail().equalsIgnoreCase(email)).findFirst();
    }
    public List<User> findAll(){
        return List.copyOf(users);
    }
}
