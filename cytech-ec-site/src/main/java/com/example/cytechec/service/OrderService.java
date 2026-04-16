package com.example.cytechec.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cytechec.dto.OrderForm;
import com.example.cytechec.entity.Cart;
import com.example.cytechec.entity.Order;
import com.example.cytechec.entity.OrderItem;
import com.example.cytechec.repository.OrderItemRepository;
import com.example.cytechec.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public Order save(Order order) {
        return orderRepository.save(order);
    }

    public OrderItem saveOrderItem(OrderItem orderItem) {
        return orderItemRepository.save(orderItem);
    }

    public Order findById(Integer id) {
        Optional<Order> order = orderRepository.findById(id);
        return order.orElse(null);
    }

    public List<Order> findByUserId(Integer userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<OrderItem> findOrderItemsByOrderId(Integer orderId) {
        return orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
    }

    @Transactional
    public Order placeOrder(Integer userId, List<Cart> cartList, OrderForm orderForm) {

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(orderForm.getTotalAmount());
        order.setStatus("受付済み");

        Order savedOrder = orderRepository.save(order);

        for (Cart cart : cartList) {
            if (cart.getProduct() == null) {
                continue;
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(savedOrder.getId());
            orderItem.setProductId(cart.getProductId());
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setPrice(cart.getProduct().getTaxPrice());

            orderItemRepository.save(orderItem);
        }

        return savedOrder;
    }
}