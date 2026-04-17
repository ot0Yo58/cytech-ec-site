package com.example.cytechec.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.cytechec.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query(value = """
        SELECT p.*
        FROM products p
        LEFT JOIN companies c ON p.company_id = c.company_id
        WHERE
            (
                :keyword IS NULL
                OR :keyword = ''
                OR p.product_name LIKE CONCAT('%', :keyword, '%')
                OR p.comment LIKE CONCAT('%', :keyword, '%')
                OR c.company_name LIKE CONCAT('%', :keyword, '%')
            )
            AND
            (
                :categoryId IS NULL
                OR p.category_id = :categoryId
            )
        ORDER BY p.product_id ASC
        """, nativeQuery = true)
    List<Product> searchProducts(String keyword, Integer categoryId);

    List<Product> findByUserIdOrderByUpdatedAtDesc(Integer userId);

    Optional<Product> findByIdAndUserId(Integer id, Integer userId);
}