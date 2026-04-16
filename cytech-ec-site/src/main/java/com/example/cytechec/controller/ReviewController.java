package com.example.cytechec.controller;

import java.security.Principal;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.cytechec.dto.ReviewForm;
import com.example.cytechec.entity.User;
import com.example.cytechec.service.ReviewService;
import com.example.cytechec.service.UserService;

@Controller
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @GetMapping("/reviews/new/{productId}")
    public String form(@PathVariable Integer productId, Model model) {
        if (!model.containsAttribute("reviewForm")) {
            ReviewForm reviewForm = new ReviewForm();
            reviewForm.setProductId(productId);
            reviewForm.setRating(5);
            model.addAttribute("reviewForm", reviewForm);
        }
        return "review/form";
    }

    @PostMapping("/reviews")
    public String create(@Valid @ModelAttribute("reviewForm") ReviewForm reviewForm,
                         BindingResult bindingResult,
                         Principal principal,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("reviewForm", reviewForm);
            return "review/form";
        }

        User loginUser = userService.findByEmail(principal.getName());
        reviewService.save(loginUser.getId(), reviewForm);

        redirectAttributes.addFlashAttribute("successMessage", "口コミを投稿しました。");
        return "redirect:/products";
    }
}