package com.example.cytechec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.cytechec.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

}