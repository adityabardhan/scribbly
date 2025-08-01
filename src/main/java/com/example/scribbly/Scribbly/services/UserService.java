package com.example.scribbly.Scribbly.services;

import java.util.UUID;
import org.springframework.stereotype.Service;
import com.example.scribbly.Scribbly.entity.User;
import com.example.scribbly.Scribbly.repository.UserRespository;
import lombok.RequiredArgsConstructor;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRespository userRepo;

    public void saveUserSettings(User user) {
        userRepo.save(user);
    }   

    public User getDefaultUser(){
        return userRepo.findById("1").orElseThrow(()-> new RuntimeException("Default user not found"));
    }

    

    public boolean checkUserExistence(String userId){
        try {
            return userRepo.existsById(userId);
        } catch (Exception e) {
            System.err.println("Error checking user existence: " + e.getMessage());
            return false;
        }
    }

    public void createDefaultUser(){
        User user = new User();
        user.setId("1");
        user.setPassword("scribbly");
        user.setDarkMode(false);
        user.setCategories(List.of("General"));
        userRepo.save(user);
    }
    
}
