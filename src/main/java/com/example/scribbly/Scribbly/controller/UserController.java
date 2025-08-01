package com.example.scribbly.Scribbly.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.scribbly.Scribbly.dto.UserDto;
import com.example.scribbly.Scribbly.entity.User;
import com.example.scribbly.Scribbly.services.NoteService;
import com.example.scribbly.Scribbly.services.UserService;

import lombok.RequiredArgsConstructor;

@RequestMapping("/user")
@Controller
@RequiredArgsConstructor

public class UserController {

    private final UserService userService;
    private final NoteService noteService;

    @GetMapping("/settings")
    public String getUserSettings(Model model) {
        User dbUser = userService.getDefaultUser();
        UserDto userDto = new UserDto();
        userDto.setPassword(dbUser.getPassword());
        userDto.setCategories(dbUser.getCategories());

        model.addAttribute("dbUser", dbUser);
        model.addAttribute("user", userDto);

        return "user/settings";
    }

    @PostMapping("/settings")
    public String saveUserSettings(Model model, @ModelAttribute("user") UserDto userDto,
            RedirectAttributes redirectAttributes) {
        String password = userDto.getPassword();
        User existingUser = userService.getDefaultUser();
        if (password == null || password.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Password cannot be empty!");
            return "redirect:/user/settings";
        }

        List<String> categories = userDto.getCategories();
        if (categories == null || categories.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "At least one category must be selected!");
            return "redirect:/user/settings";
        }


        // if(existingUser.getPassword().equals(password)) {
        //     redirectAttributes.addFlashAttribute("error", "New password cannot be the same as the old password");
        //     return "redirect:/user/settings";
        // }


        
        existingUser.setPassword(password);
        existingUser.setId("1");
        existingUser.setDarkMode(userDto.getDarkMode());
        existingUser.setCategories(categories);

        try {
            userService.saveUserSettings(existingUser);
            redirectAttributes.addFlashAttribute("success", "Settings saved successfully!");
            return "redirect:/user/settings";
        }
        
        catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save settings. Refresh & Try Again!!");
            return "redirect:/user/settings";
        }

    }

    

}
