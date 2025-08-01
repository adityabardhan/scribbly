package com.example.scribbly.Scribbly.entity;
import java.util.List;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Data @AllArgsConstructor @NoArgsConstructor
public class User {

    @Id
    @Column(nullable = false)
    private String id;
    private String password;
    private List<String> categories;
    private Boolean darkMode;
    
    
}
