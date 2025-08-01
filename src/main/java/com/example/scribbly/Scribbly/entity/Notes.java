package com.example.scribbly.Scribbly.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
public class Notes {

    @Id
    @Column(nullable = false)
    private String id;
    @Column(nullable = false)
    private String title;
    @Lob
    @Column(nullable = false,columnDefinition= "LONGTEXT")
    private String content;
    private String category;
    private Boolean isLocked;
    private String author;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable = false,updatable = true)
    private LocalDateTime updatedAt;
    
}
