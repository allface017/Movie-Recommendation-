package org.example.movierecommendation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.dto.RegisterRequest;
import org.example.movierecommendation.entity.User;
import org.example.movierecommendation.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthMvcController {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest request, 
                          BindingResult result, 
                          Model model) {
        
        if (result.hasErrors()) {
            model.addAttribute("error", "入力内容に誤りがあります");
            return "login";
        }
        
        if (userRepository.existsByUsername(request.getUsername())) {
            model.addAttribute("error", "このユーザー名は既に使用されています");
            return "login";
        }
        
        try {
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            userRepository.save(user);
            
            model.addAttribute("message", "登録が完了しました。ログインしてください。");
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", "登録に失敗しました");
            return "login";
        }
    }
}
