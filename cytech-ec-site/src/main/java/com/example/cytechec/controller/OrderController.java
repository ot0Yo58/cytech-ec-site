package com.example.cytechec.controller;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.cytechec.dto.OrderForm;
import com.example.cytechec.entity.Cart;
import com.example.cytechec.entity.Order;
import com.example.cytechec.entity.User;
import com.example.cytechec.service.CartService;
import com.example.cytechec.service.OrderService;
import com.example.cytechec.service.UserService;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final UserService userService;

    public OrderController(OrderService orderService, CartService cartService, UserService userService) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping("/order/input")
    public String input(Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());
        List<Cart> cartList = cartService.findByUserIdWithProduct(loginUser.getId());

        OrderForm orderForm = new OrderForm();
        orderForm.setName(loginUser.getUserName());
        orderForm.setAddress(loginUser.getUserAddress());
        orderForm.setTotalAmount(cartService.getTotalTaxAmount(cartList));

        model.addAttribute("orderForm", orderForm);
        return "order/input";
    }

    @PostMapping("/order/confirm")
    public String confirm(@Valid OrderForm orderForm, BindingResult bindingResult, Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());
        List<Cart> cartList = cartService.findByUserIdWithProduct(loginUser.getId());

        orderForm.setTotalAmount(cartService.getTotalTaxAmount(cartList));

        if (bindingResult.hasErrors()) {
            model.addAttribute("orderForm", orderForm);
            return "order/input";
        }

        model.addAttribute("orderForm", orderForm);
        return "order/confirm";
    }

    @PostMapping("/order/complete")
    public String complete(OrderForm orderForm, Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());

        List<Cart> purchasedCartList = cartService.findByUserIdWithProduct(loginUser.getId());

        orderForm.setTotalAmount(cartService.getTotalTaxAmount(purchasedCartList));

        Order savedOrder = orderService.placeOrder(loginUser.getId(), purchasedCartList, orderForm);

        int totalCount = purchasedCartList.stream()
                .mapToInt(Cart::getQuantity)
                .sum();

        int totalTaxAmount = cartService.getTotalTaxAmount(purchasedCartList);

        model.addAttribute("orderForm", orderForm);
        model.addAttribute("order", savedOrder);
        model.addAttribute("purchasedCartList", purchasedCartList);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalTaxAmount", totalTaxAmount);

        cartService.clearCartByUserId(loginUser.getId());

        return "order/complete";
    }
}