package com.example.cytechec.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.cytechec.dto.ProductManageForm;
import com.example.cytechec.dto.ProductSearchForm;
import com.example.cytechec.entity.Category;
import com.example.cytechec.entity.Company;
import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.User;
import com.example.cytechec.repository.CategoryRepository;
import com.example.cytechec.repository.CompanyRepository;
import com.example.cytechec.repository.ProductRepository;
import com.example.cytechec.repository.UserRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository,
                          CompanyRepository companyRepository,
                          CategoryRepository categoryRepository,
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.companyRepository = companyRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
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

    public Product findByIdAndUserId(Integer id, Integer userId) {
        Optional<Product> product = productRepository.findByIdAndUserId(id, userId);
        if (product.isEmpty()) {
            return null;
        }
        return enrichOne(product.get());
    }

    public List<Product> findByUserId(Integer userId) {
        return enrich(productRepository.findByUserIdOrderByUpdatedAtDesc(userId));
    }

    public Product save(Product product) {
        return enrichOne(productRepository.save(product));
    }

    public Product createByUser(Integer userId, ProductManageForm form) {
        Product product = new Product();
        applyForm(product, form);
        product.setUserId(userId);
        return save(product);
    }

    public Product updateByUser(Integer productId, Integer userId, ProductManageForm form) {
        Product product = findByIdAndUserId(productId, userId);
        if (product == null) {
            return null;
        }

        applyForm(product, form);
        product.setUserId(userId);
        return save(product);
    }

    public boolean deleteByUser(Integer productId, Integer userId) {
        Optional<Product> product = productRepository.findByIdAndUserId(productId, userId);
        if (product.isEmpty()) {
            return false;
        }

        productRepository.delete(product.get());
        return true;
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .collect(Collectors.toList());
    }

    public List<Company> findAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .collect(Collectors.toList());
    }

    public ProductManageForm toManageForm(Product product) {
        ProductManageForm form = new ProductManageForm();
        form.setProductName(product.getProductName());
        form.setPrice(product.getPrice());
        form.setStock(product.getStock());
        form.setComment(product.getComment());
        form.setImgPath(product.getImgPath());
        form.setCurrentImgPath(product.getImgPath());
        form.setCompanyId(product.getCompanyId());
        form.setCategoryId(product.getCategoryId());
        form.setIncludeTax(product.getIncludeTax() != null ? product.getIncludeTax() : 1);
        return form;
    }

    private void applyForm(Product product, ProductManageForm form) {
        product.setProductName(form.getProductName());
        product.setPrice(form.getPrice());
        product.setStock(form.getStock());
        product.setComment(form.getComment());

        if (form.getImgPath() == null || form.getImgPath().isBlank()) {
            product.setImgPath("/img/no-image.svg");
        } else {
            product.setImgPath(form.getImgPath());
        }

        product.setCompanyId(form.getCompanyId());
        product.setCategoryId(form.getCategoryId());
        product.setIncludeTax(form.getIncludeTax());
        product.setTaxPrice(null);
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

        if (product.getUserId() != null) {
            Optional<User> user = userRepository.findById(product.getUserId());
            user.ifPresent(value -> product.setSellerUserName(value.getUserName()));
        }

        return product;
    }
}