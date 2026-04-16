package com.example.cytechec.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.cytechec.entity.Category;
import com.example.cytechec.entity.SaleItem;
import com.example.cytechec.service.ProductService;
import com.example.cytechec.service.SaleItemService;

@Controller
public class HomeController {

    private final SaleItemService saleItemService;
    private final ProductService productService;

    public HomeController(SaleItemService saleItemService, ProductService productService) {
        this.saleItemService = saleItemService;
        this.productService = productService;
    }

    @GetMapping("/")
    public String top(Model model) {
        List<SaleItem> saleItemList = saleItemService.findActiveSales();
        List<Category> categoryList = productService.findAllCategories();

        model.addAttribute("saleItemList", saleItemList);
        model.addAttribute("categoryList", categoryList);

        return "home/top";
    }
}