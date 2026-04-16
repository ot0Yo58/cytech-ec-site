package com.example.cytechec.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.cytechec.dto.ProductSearchForm;
import com.example.cytechec.entity.Category;
import com.example.cytechec.entity.Company;
import com.example.cytechec.entity.Product;
import com.example.cytechec.repository.CategoryRepository;
import com.example.cytechec.repository.CompanyRepository;
import com.example.cytechec.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CompanyRepository companyRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.companyRepository = companyRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> findAll() {
        return enrich(productRepository.findAll());
    }

    public List<Product> search(ProductSearchForm form) {
        String keyword = null;
        Integer categoryId = null;

        if (form != null) {
            keyword = form.getKeyword();
            categoryId = form.getCategoryId();

            if (keyword != null) {
                keyword = keyword.trim();
                if (keyword.isBlank()) {
                    keyword = null;
                }
            }
        }

        List<Product> products = productRepository.searchProducts(keyword, categoryId);
        return enrich(products);
    }

    public Product findById(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isEmpty()) {
            return null;
        }
        return enrichOne(product.get());
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .collect(Collectors.toList());
    }

    private List<Product> enrich(List<Product> productList) {
        return productList.stream()
                .map(this::enrichOne)
                .collect(Collectors.toList());
    }

    private Product enrichOne(Product product) {
        if (product == null) {
            return null;
        }

        if (product.getCompanyId() != null) {
            Optional<Company> company = companyRepository.findById(product.getCompanyId());
            company.ifPresent(value -> product.setCompanyName(value.getCompanyName()));
        }

        if (product.getCategoryId() != null) {
            Optional<Category> category = categoryRepository.findById(product.getCategoryId());
            category.ifPresent(value -> product.setCategoryName(value.getCategoryName()));
        }

        return product;
    }
}