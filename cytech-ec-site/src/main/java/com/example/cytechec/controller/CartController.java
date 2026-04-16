package com.example.cytechec.controller;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.cytechec.dto.CartAddForm;
import com.example.cytechec.entity.Cart;
import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.User;
import com.example.cytechec.service.CartService;
import com.example.cytechec.service.ProductService;
import com.example.cytechec.service.UserService;

@Controller
public class CartController {

    private final CartService cartService;
    private final UserService userService;
    private final ProductService productService;

    public CartController(CartService cartService, UserService userService, ProductService productService) {
        this.cartService = cartService;
        this.userService = userService;
        this.productService = productService;
    }

    @GetMapping("/cart/add/{productId}")
    public String addPage(@PathVariable Integer productId, Model model) {
        Product product = productService.findById(productId);

        if (product == null) {
            model.addAttribute("product", null);
            return "cart/add";
        }

        if (!model.containsAttribute("cartAddForm")) {
            CartAddForm cartAddForm = new CartAddForm();
            cartAddForm.setProductId(product.getId());
            cartAddForm.setQuantity(1);
            model.addAttribute("cartAddForm", cartAddForm);
        }

        model.addAttribute("product", product);
        return "cart/add";
    }

    @PostMapping("/cart/add")
    public String add(@Valid @ModelAttribute("cartAddForm") CartAddForm cartAddForm,
                      BindingResult bindingResult,
                      Principal principal,
                      Model model) {

        Product product = productService.findById(cartAddForm.getProductId());

        if (product == null) {
            model.addAttribute("product", null);
            return "cart/add";
        }

        if (cartAddForm.getQuantity() != null
                && product.getStock() != null
                && cartAddForm.getQuantity() > product.getStock()) {
            bindingResult.rejectValue("quantity", "overStock", "在庫数を超える数量は指定できません。");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("product", product);
            return "cart/add";
        }

        User loginUser = userService.findByEmail(principal.getName());
        if (loginUser != null) {
            cartService.addToCart(loginUser.getId(), cartAddForm);
        }

        return "redirect:/cart?added=1";
    }

    @GetMapping("/cart")
    public String detail(@RequestParam(required = false) String added, Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());
        List<Cart> cartList = cartService.findByUserIdWithProduct(loginUser.getId());

        if (added != null) {
            model.addAttribute("message", "商品をカートに追加しました。");
        }

        model.addAttribute("cartList", cartList);
        model.addAttribute("totalCount", cartService.getTotalCount(cartList));
        model.addAttribute("totalAmount", cartService.getTotalAmount(cartList));
        model.addAttribute("totalTaxAmount", cartService.getTotalTaxAmount(cartList));

        return "cart/detail";
    }

    @PostMapping("/cart/update")
    public String update(Integer cartId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            quantity = 1;
        }
        cartService.updateQuantity(cartId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/delete")
    public String delete(Integer cartId) {
        cartService.deleteById(cartId);
        return "redirect:/cart";
    }
}