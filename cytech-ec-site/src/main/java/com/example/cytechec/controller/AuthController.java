package com.example.cytechec.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.cytechec.dto.UserRegisterForm;
import com.example.cytechec.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new UserRegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("userForm") UserRegisterForm userForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (userService.findByEmail(userForm.getEmail()) != null) {
            bindingResult.rejectValue("email", "duplicate", "このメールアドレスは既に登録されています。");
        }

        if (userForm.getPassword() != null
                && userForm.getPasswordConfirm() != null
                && !userForm.getPassword().equals(userForm.getPasswordConfirm())) {
            bindingResult.rejectValue("passwordConfirm", "mismatch", "確認用パスワードが一致しません。");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("userForm", userForm);
            return "auth/register";
        }

        userService.register(userForm);
        redirectAttributes.addFlashAttribute("successMessage", "ユーザー登録が完了しました。ログインしてください。");
        return "redirect:/login";
    }
}