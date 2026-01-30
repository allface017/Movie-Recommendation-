package org.example.movierecommendation.controller;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.dto.GenreDto;
import org.example.movierecommendation.service.MovieService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MovieService movieService;

    @ModelAttribute
    public void addGenresToModel(Model model) {
        try {
            List<GenreDto> genres = movieService.getGenres();
            model.addAttribute("genres", genres);
        } catch (Exception e) {
            model.addAttribute("genres", List.of());
        }
    }
    
    @GetMapping("/")
    public String root(Principal principal) {
        if (principal != null) {
            return "redirect:/home";
        }
        return "redirect:/login";
    }
    
    @GetMapping("/login")
    public String login(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model,
            Principal principal) {
        
        // Already logged in, redirect to home
        if (principal != null) {
            return "redirect:/home";
        }
        
        if (error != null) {
            model.addAttribute("error", "ユーザー名またはパスワードが正しくありません");
        }
        
        if (logout != null) {
            model.addAttribute("message", "ログアウトしました");
        }
        
        return "login";
    }
    
    @GetMapping("/register")
    public String register(Principal principal) {
        if (principal != null) {
            return "redirect:/home";
        }
        return "login";
    }
    
    @GetMapping("/home")
    public String home(Model model, Principal principal) {
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        return "index";
    }
}
