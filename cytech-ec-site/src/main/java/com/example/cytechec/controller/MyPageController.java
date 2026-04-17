package com.example.cytechec.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.cytechec.entity.Order;
import com.example.cytechec.entity.OrderItem;
import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.User;
import com.example.cytechec.service.OrderService;
import com.example.cytechec.service.ProductService;
import com.example.cytechec.service.UserService;

@Controller
public class MyPageController {

    private final UserService userService;
    private final OrderService orderService;
    private final ProductService productService;

    public MyPageController(UserService userService, OrderService orderService, ProductService productService) {
        this.userService = userService;
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping("/mypage")
    public String index(Model model, Principal principal) {
        User loginUser = userService.findByEmail(principal.getName());
        model.addAttribute("user", loginUser);

        List<Order> orderList = orderService.findByUserId(loginUser.getId());
        List<Product> myProductList = productService.findByUserId(loginUser.getId());

        Map<Integer, List<OrderItem>> orderItemsMap = new LinkedHashMap<>();
        Map<Integer, Product> productMap = new HashMap<>();

        for (Order order : orderList) {
            List<OrderItem> orderItems = orderService.findOrderItemsByOrderId(order.getId());
            orderItemsMap.put(order.getId(), orderItems);

            for (OrderItem item : orderItems) {
                if (!productMap.containsKey(item.getProductId())) {
                    Product product = productService.findById(item.getProductId());
                    productMap.put(item.getProductId(), product);
                }
            }
        }

        model.addAttribute("orderList", orderList);
        model.addAttribute("orderItemsMap", orderItemsMap);
        model.addAttribute("productMap", productMap);
        model.addAttribute("myProductList", myProductList);

        return "mypage/index";
    }
}