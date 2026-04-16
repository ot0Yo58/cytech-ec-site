package com.example.cytechec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.cytechec.entity.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {

}