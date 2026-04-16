package com.example.cytechec.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.cytechec.entity.SaleItem;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {

    List<SaleItem> findAllByOrderByStartMonthDesc();
}