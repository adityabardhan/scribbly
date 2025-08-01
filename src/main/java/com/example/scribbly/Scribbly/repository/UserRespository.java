package com.example.scribbly.Scribbly.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.scribbly.Scribbly.entity.User;
@Repository
public interface UserRespository extends JpaRepository<User, String> {
    
    
}
