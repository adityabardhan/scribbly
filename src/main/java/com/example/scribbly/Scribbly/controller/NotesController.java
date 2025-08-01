package com.example.scribbly.Scribbly.controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.jsoup.Jsoup;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.scribbly.Scribbly.dto.NotesDto;
import com.example.scribbly.Scribbly.entity.Notes;
import com.example.scribbly.Scribbly.entity.User;
import com.example.scribbly.Scribbly.exception.GenericException;
import com.example.scribbly.Scribbly.services.NoteService;
import com.example.scribbly.Scribbly.services.UserService;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequestMapping("/notes")
@Controller
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings({ "unused", "UnnecessaryReturnStatement" })
public class NotesController {

    private final NoteService noteService;
    private final UserService userService;

    @GetMapping("/home")
    public String retHome(Model model) {
        List<Notes> notesList = noteService.homePageNotes();
        model.addAttribute("notes", notesList);
        return "notes/home";
    }

    @GetMapping("/list")
    public String getAllNotes(Model model) {
        List<Notes> notesList = noteService.getAllNotes();
        model.addAttribute("notes", notesList);
        return "notes/list";
    }

    @GetMapping("/add")
    public String addNote(Model model, NotesDto notesDTO) {
        model.addAttribute("notes", notesDTO);
        User defaultUser = userService.getDefaultUser();
        List<String> categories = defaultUser.getCategories();
        model.addAttribute("categories", categories);
        return "notes/add";
    }

    @PostMapping("/add")
    public String saveNote(@Valid @ModelAttribute("notes") NotesDto notes, Model model, BindingResult result,
            RedirectAttributes redirectAttributes) {

        String title = notes.getTitle();
        String content = Jsoup.parse(notes.getContent()).text();
        log.info("Raw Content --> " + notes.getContent());
        log.info("Content --> " + content);

        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Title is a mandatory field. Cannot be empty.");
            return "redirect:/notes/add";
        }

        if (content == null || content.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Empty Content is not accepted. Please write something.");
            return "redirect:/notes/add";
        }

        Notes saveNotes = new Notes();
        saveNotes.setTitle(notes.getTitle());
        saveNotes.setContent(notes.getContent());
        saveNotes.setAuthor("User");
        saveNotes.setCategory(notes.getCategory());

        try {
            noteService.saveNote(saveNotes);
            redirectAttributes.addFlashAttribute("success", "Note saved successfully!");
            return "redirect:/notes/home";
        } catch (Exception e) {
            log.error("Error saving note: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to save note. Please try again.");
            return "notes/add";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteNotes(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {

        try {
            noteService.deleteNote(id);
            log.info("Note deleted successfully");
            redirectAttributes.addFlashAttribute("success", "Note deleted successfully!");

        } catch (Exception e) {
            log.error("Error deleting note: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to delete note. Please try again.");
        }
        return "redirect:/notes/home";
    }

    @PostMapping("/deleteAll")
    public String deleteAllNotes(RedirectAttributes redirectAttributes) {
        try {
            noteService.deleteAllNotes();
            redirectAttributes.addFlashAttribute("success", "All notes deleted successfully!");
            return "redirect:/user/settings";
        } catch (GenericException e) {
            redirectAttributes.addFlashAttribute("error", "No notes found to delete. All notes are already deleted!");
            return "redirect:/user/settings";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete notes. Please try again.");
            return "redirect:/user/settings";
        }
    }

    @PostMapping("/lock/{id}")
    public String lockNote(@PathVariable("id") String id) {
        try {
            noteService.lockNotes(id);
        } catch (Exception e) {
            log.error("Error encountered while locking notes");
            return "notes/home";
        }
        return "notes/home";
    }

    @PostMapping("/unlock/{id}")
    public ResponseEntity<Boolean> unlockNote(@PathVariable("id") String id, @RequestParam String password) {
        try {
            Boolean unlock = noteService.unlockNotes(id, password);
            if (unlock) {
                System.out.println("NOTE IS UNLOCKED =======>> ");
                return ResponseEntity.ok(true);
                // return "redirect:/notes/list";
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(false);
            }
        } catch (Exception e) {
            log.error("Error encountered while unlocking note");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
            // return "redirect:/notes/list";
        }

        // return "notes/list";
    }

    @GetMapping("/edit/{id}")
    public String editNotes(@PathVariable("id") String id, Model model) {
        String password = userService.getDefaultUser().getPassword();
        Notes note = noteService.getNotesByID(id);
        List<String> categories = userService.getDefaultUser().getCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("note", note);
        model.addAttribute("password", password);
        return "notes/edit";
    }

    @PostMapping("/edit/{id}")
    public String editNotes(@ModelAttribute("notesDto") NotesDto notesDto, @PathVariable("id") String id) {

        Notes newNotes = noteService.getNotesByID(id);
        newNotes.setTitle(notesDto.getTitle());
        newNotes.setCategory(notesDto.getCategory());
        newNotes.setContent(notesDto.getContent());

        try {
            noteService.updateNotes(newNotes);
        } catch (Exception e) {
            return "redirect:/notes/edit{id}";
        }

        return "redirect:/notes/home";
    }

    @GetMapping("/export/pdf")
    public void exportToPDF(HttpServletResponse response) throws IOException, DocumentException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=scribbly-notes.pdf");
        
        List<Notes> listNotes = noteService.getAllNotes();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM, yyyy h:mm a");
        
        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font font = FontFactory.getFont(FontFactory.TIMES_BOLD,15);
        document.add(new Paragraph("Scribbly-Notes",font));
        document.add(new Paragraph(" "));

        Font contentFont = FontFactory.getFont(FontFactory.TIMES_ROMAN,12);

        for (Notes notes:listNotes){
            String content = Jsoup.parse(notes.getContent()).text();
            if (Boolean.TRUE.equals(notes.getIsLocked())) {
                content = "Cannot Display the Content, because this note has been locked by the user. To view it, first unlock and then export to pdf";
            }
            document.add(new Paragraph("Title: " + notes.getTitle(),contentFont));
            document.add(new Paragraph("Category: " + notes.getCategory(),contentFont));
            document.add(new Paragraph("Content: " + content,contentFont));

            String creation =notes.getCreatedAt().format(formatter);
            String updation = notes.getUpdatedAt().format(formatter);
            document.add(new Paragraph("Creation Time: " + creation,contentFont));
            document.add(new Paragraph("Last Update: " + updation,contentFont));
            document.add(new Paragraph(" "));
        }

        document.close();
    }
}
