package com.example.cytechec.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.cytechec.entity.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    List<Cart> findByUserId(Integer userId);

    Cart findByUserIdAndProductId(Integer userId, Integer productId);

    long countByProductId(Integer productId);
}