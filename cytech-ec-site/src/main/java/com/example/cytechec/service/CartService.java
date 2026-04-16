package com.example.cytechec.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.cytechec.dto.CartAddForm;
import com.example.cytechec.entity.Cart;
import com.example.cytechec.entity.Product;
import com.example.cytechec.repository.CartRepository;
import com.example.cytechec.repository.ProductRepository;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public Cart addToCart(Integer userId, CartAddForm form) {
        Cart existingCart = cartRepository.findByUserIdAndProductId(userId, form.getProductId());

        if (existingCart != null) {
            int newQuantity = existingCart.getQuantity() + form.getQuantity();
            existingCart.setQuantity(newQuantity);
            return cartRepository.save(existingCart);
        }

        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(form.getProductId());
        cart.setQuantity(form.getQuantity());

        return cartRepository.save(cart);
    }

    public List<Cart> findByUserIdWithProduct(Integer userId) {
        List<Cart> cartList = cartRepository.findByUserId(userId);

        for (Cart cart : cartList) {
            if (cart.getProductId() != null) {
                Optional<Product> product = productRepository.findById(cart.getProductId());
                product.ifPresent(cart::setProduct);
            }
        }

        return cartList;
    }

    public void updateQuantity(Integer cartId, Integer quantity) {
        Optional<Cart> optionalCart = cartRepository.findById(cartId);
        if (optionalCart.isEmpty()) {
            return;
        }

        Cart cart = optionalCart.get();
        cart.setQuantity(quantity == null || quantity < 1 ? 1 : quantity);
        cartRepository.save(cart);
    }

    public void deleteById(Integer id) {
        cartRepository.deleteById(id);
    }

    public void clearCartByUserId(Integer userId) {
        List<Cart> cartList = cartRepository.findByUserId(userId);
        cartRepository.deleteAll(cartList);
    }

    public int getTotalCount(List<Cart> cartList) {
        return cartList.stream()
                .mapToInt(Cart::getQuantity)
                .sum();
    }

    public int getTotalAmount(List<Cart> cartList) {
        return cartList.stream()
                .mapToInt(cart -> {
                    if (cart.getProduct() == null || cart.getProduct().getPrice() == null) {
                        return 0;
                    }
                    return cart.getProduct().getPrice() * cart.getQuantity();
                })
                .sum();
    }

    public int getTotalTaxAmount(List<Cart> cartList) {
        return cartList.stream()
                .mapToInt(cart -> {
                    if (cart.getProduct() == null || cart.getProduct().getTaxPrice() == null) {
                        return 0;
                    }
                    return cart.getProduct().getTaxPrice() * cart.getQuantity();
                })
                .sum();
    }
}