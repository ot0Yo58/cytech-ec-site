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

import com.example.cytechec.dto.ProductManageForm;
import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.User;
import com.example.cytechec.service.ProductService;
import com.example.cytechec.service.UserService;

@Controller
public class MyPageProductController {

    private final ProductService productService;
    private final UserService userService;

    public MyPageProductController(ProductService productService, UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping("/mypage/products")
    public String list(Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());
        model.addAttribute("productList", productService.findByUserId(loginUser.getId()));
        return "mypage/product-list";
    }

    @GetMapping("/mypage/products/new")
    public String createForm(Model model) {
        ProductManageForm productForm = new ProductManageForm();
        productForm.setIncludeTax(1);
        setFormCommonAttributes(model, productForm, true, null);
        return "mypage/product-form";
    }

    @PostMapping("/mypage/products")
    public String create(@Valid @ModelAttribute("productForm") ProductManageForm productForm,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            setFormCommonAttributes(model, productForm, true, null);
            return "mypage/product-form";
        }

        User loginUser = userService.findByEmail(principal.getName());
        productService.createByUser(loginUser.getId(), productForm);
        redirectAttributes.addFlashAttribute("successMessage", "商品を登録しました。");
        return "redirect:/mypage/products";
    }

    @GetMapping("/mypage/products/{id}/edit")
    public String editForm(@PathVariable Integer id,
                           Model model,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {

        User loginUser = userService.findByEmail(principal.getName());
        Product product = productService.findByIdAndUserId(id, loginUser.getId());

        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つからないか、編集権限がありません。");
            return "redirect:/mypage/products";
        }

        ProductManageForm productForm = productService.toManageForm(product);
        setFormCommonAttributes(model, productForm, false, id);
        return "mypage/product-form";
    }

    @PostMapping("/mypage/products/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("productForm") ProductManageForm productForm,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            setFormCommonAttributes(model, productForm, false, id);
            return "mypage/product-form";
        }

        User loginUser = userService.findByEmail(principal.getName());
        Product updated = productService.updateByUser(id, loginUser.getId(), productForm);

        if (updated == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つからないか、編集権限がありません。");
            return "redirect:/mypage/products";
        }

        redirectAttributes.addFlashAttribute("successMessage", "商品を更新しました。");
        return "redirect:/mypage/products";
    }

    @PostMapping("/mypage/products/{id}/delete")
    public String delete(@PathVariable Integer id,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {

        User loginUser = userService.findByEmail(principal.getName());
        boolean deleted = productService.deleteByUser(id, loginUser.getId());

        if (!deleted) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つからないか、削除権限がありません。");
            return "redirect:/mypage/products";
        }

        redirectAttributes.addFlashAttribute("successMessage", "商品を削除しました。");
        return "redirect:/mypage/products";
    }

    private void setFormCommonAttributes(Model model,
                                         ProductManageForm productForm,
                                         boolean isNew,
                                         Integer productId) {
        model.addAttribute("productForm", productForm);
        model.addAttribute("companyList", productService.findAllCompanies());
        model.addAttribute("categoryList", productService.findAllCategories());
        model.addAttribute("isNew", isNew);
        model.addAttribute("productId", productId);
        model.addAttribute("formAction", isNew ? "/mypage/products" : "/mypage/products/" + productId);
    }
}