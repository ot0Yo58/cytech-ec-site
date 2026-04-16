package com.example.cytechec.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.cytechec.dto.CartAddForm;
import com.example.cytechec.dto.ProductSearchForm;
import com.example.cytechec.entity.Category;
import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.Review;
import com.example.cytechec.service.ProductService;
import com.example.cytechec.service.ReviewService;

@Controller
public class ProductController {

    private final ProductService productService;
    private final ReviewService reviewService;

    public ProductController(ProductService productService, ReviewService reviewService) {
        this.productService = productService;
        this.reviewService = reviewService;
    }

    @GetMapping("/products")
    public String list(ProductSearchForm productSearchForm, Model model) {

        if (productSearchForm == null) {
            productSearchForm = new ProductSearchForm();
        }

        List<Product> productList = productService.search(productSearchForm);
        List<Category> categoryList = productService.findAllCategories();

        model.addAttribute("productSearchForm", productSearchForm);
        model.addAttribute("productList", productList);
        model.addAttribute("categoryList", categoryList);

        return "product/list";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Integer id, Model model) {

        Product product = productService.findById(id);
        if (product == null) {
            model.addAttribute("product", null);
            return "product/detail";
        }

        CartAddForm cartAddForm = new CartAddForm();
        cartAddForm.setProductId(product.getId());
        cartAddForm.setQuantity(1);

        List<Review> reviewList = reviewService.findByProductId(id);

        model.addAttribute("product", product);
        model.addAttribute("cartAddForm", cartAddForm);
        model.addAttribute("reviewList", reviewList);

        return "product/detail";
    }
}