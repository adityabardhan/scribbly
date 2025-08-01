package com.example.scribbly.Scribbly.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.scribbly.Scribbly.services.UserService;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class Runner {

    private final UserService userService;

    @Bean
    public CommandLineRunner commandLineRunner() {
        return args -> {
            if (!userService.checkUserExistence("1")) {
                userService.createDefaultUser();
            } 
        };

    }
}
