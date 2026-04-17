package com.example.cytechec.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.cytechec.dto.ProductForm;
import com.example.cytechec.entity.Product;
import com.example.cytechec.service.ProductService;

@Controller
public class ProductManageController {

    private final ProductService productService;

    public ProductManageController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("productForm")) {
            ProductForm form = new ProductForm();
            form.setIncludeTax(1);
            model.addAttribute("productForm", form);
        }

        setCommonModel(model);
        model.addAttribute("formTitle", "商品登録画面");
        model.addAttribute("formAction", "/products/new");
        model.addAttribute("isEdit", false);

        return "product/form";
    }

    @PostMapping("/products/new")
    public String create(@Valid @ModelAttribute("productForm") ProductForm productForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            setCommonModel(model);
            model.addAttribute("formTitle", "商品登録画面");
            model.addAttribute("formAction", "/products/new");
            model.addAttribute("isEdit", false);
            return "product/form";
        }

        Product savedProduct = productService.create(productForm);
        redirectAttributes.addFlashAttribute("successMessage", "商品を登録しました。");
        return "redirect:/products/" + savedProduct.getId();
    }

    @GetMapping("/products/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        Product product = productService.findById(id);

        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つかりません。");
            return "redirect:/products";
        }

        if (!model.containsAttribute("productForm")) {
            model.addAttribute("productForm", productService.toForm(product));
        }

        setCommonModel(model);
        model.addAttribute("product", product);
        model.addAttribute("formTitle", "商品編集画面");
        model.addAttribute("formAction", "/products/" + id + "/edit");
        model.addAttribute("isEdit", true);

        return "product/form";
    }

    @PostMapping("/products/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("productForm") ProductForm productForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        Product product = productService.findById(id);
        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "対象の商品が見つかりません。");
            return "redirect:/products";
        }

        if (bindingResult.hasErrors()) {
            setCommonModel(model);
            model.addAttribute("product", product);
            model.addAttribute("formTitle", "商品編集画面");
            model.addAttribute("formAction", "/products/" + id + "/edit");
            model.addAttribute("isEdit", true);
            return "product/form";
        }

        Product updatedProduct = productService.update(id, productForm);
        redirectAttributes.addFlashAttribute("successMessage", "商品を更新しました。");
        return "redirect:/products/" + updatedProduct.getId();
    }

    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        String validationMessage = productService.validateDelete(id);

        if (validationMessage != null) {
            redirectAttributes.addFlashAttribute("errorMessage", validationMessage);
            return "redirect:/products/" + id;
        }

        productService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "商品を削除しました。");
        return "redirect:/products";
    }

    private void setCommonModel(Model model) {
        model.addAttribute("companyList", productService.findAllCompanies());
        model.addAttribute("categoryList", productService.findAllCategories());
    }
}