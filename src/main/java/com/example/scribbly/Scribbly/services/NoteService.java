package com.example.scribbly.Scribbly.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.scribbly.Scribbly.entity.Notes;
import com.example.scribbly.Scribbly.exception.GenericException;
import com.example.scribbly.Scribbly.repository.NotesRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NotesRepository noteRepo;
    private final UserService userService;

    public void saveNote(Notes note) {
        note.setId(UUID.randomUUID().toString()); // Generate a unique ID for the note
        noteRepo.save(note);
    }

    public List<Notes> homePageNotes() {
        return noteRepo.homePageList();
    }

    public List<Notes> getAllNotes(){
        return noteRepo.findAllNotes();
    }

    @Transactional
    public void deleteNote(String id) {
        noteRepo.deleteById(id);
    }

    public void lockNotes(String id) {
        Optional<Notes> currNote = noteRepo.findById(id);
        if (currNote.isPresent()) {
            Notes note = currNote.get();
            note.setIsLocked(true);
            noteRepo.save(note);
        } else {
            throw new GenericException("Note not found with id: " + id);
        }
    }

    public Boolean unlockNotes(String id, String password) {
        Optional<Notes> currNote = noteRepo.findById(id);
        if (currNote.isPresent()) {
            Notes note = currNote.get();
            String currPassword = userService.getDefaultUser().getPassword();
            System.out.println("Provided Password:::: " + password);
            System.out.println("Database Password::: " + currPassword);
            if (currPassword.equals(password)) {
                note.setIsLocked(false);
                noteRepo.save(note);
                return true;
            }

        } else {
            throw new GenericException("No ID: " + id + " found in the database");
        }
        return false;
    }

    public Notes getNotesByID(String id) {
        Notes notes = noteRepo.findById(id).orElseThrow(() -> new GenericException("No notes found with ID: " + id));
        return notes;

    }

    public void updateNotes(Notes note){
        noteRepo.save(note);
    }

    public void deleteAllNotes() {
        List<Notes> notes = noteRepo.findAll();
        if (notes == null || notes.isEmpty()) {
            throw new GenericException("No notes found to delete");
        }
        noteRepo.deleteAll();

    }


}
