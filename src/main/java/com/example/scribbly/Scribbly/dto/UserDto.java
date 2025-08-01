package com.example.scribbly.Scribbly.dto;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {

    private String id;
    private String password;
    private Boolean darkMode;
    private List<String> categories = new ArrayList<>();
    
}
