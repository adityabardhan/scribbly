package com.example.scribbly.Scribbly.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.scribbly.Scribbly.entity.Notes;

import jakarta.transaction.Transactional;

@Repository
public interface  NotesRepository extends JpaRepository<Notes, String> {
    
    @Query("SELECT n FROM Notes n ORDER BY n.createdAt ASC LIMIT 6")
    List<Notes> homePageList();

    @Query("SELECT n from Notes n ORDER BY n.createdAt ASC")
    List<Notes> findAllNotes();


    
}
