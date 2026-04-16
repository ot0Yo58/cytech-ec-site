package com.example.cytechec.controller;

import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.cytechec.entity.Category;
import com.example.cytechec.service.ProductService;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final ProductService productService;

    public GlobalControllerAdvice(ProductService productService) {
        this.productService = productService;
    }

    @ModelAttribute("headerCategoryList")
    public List<Category> setHeaderCategoryList() {
        return productService.findAllCategories();
    }
}