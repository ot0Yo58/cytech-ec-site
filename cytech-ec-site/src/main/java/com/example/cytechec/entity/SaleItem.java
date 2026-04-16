package com.example.cytechec.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "sales_items")
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sale_item_id")
    private Integer id;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(name = "company_id", nullable = false)
    private Integer companyId;

    @Column(name = "sale_name", nullable = false, columnDefinition = "TEXT")
    private String saleName;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "discount_rate", nullable = false)
    private Integer discountRate;

    @Column(name = "sales_img_path", nullable = false, length = 255)
    private String salesImgPath;

    @Column(name = "start_month")
    private LocalDateTime startMonth;

    @Column(name = "end_month")
    private LocalDateTime endMonth;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Transient
    private String productName;

    @Transient
    private String companyName;

    @Transient
    private String productImgPath;

    @Transient
    private Integer originalTaxPrice;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getSaleName() {
        return saleName;
    }

    public void setSaleName(String saleName) {
        this.saleName = saleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDiscountRate() {
        return discountRate == null ? 0 : discountRate;
    }

    public void setDiscountRate(Integer discountRate) {
        this.discountRate = discountRate;
    }

    public String getSalesImgPath() {
        return salesImgPath;
    }

    public void setSalesImgPath(String salesImgPath) {
        this.salesImgPath = salesImgPath;
    }

    public LocalDateTime getStartMonth() {
        return startMonth;
    }

    public void setStartMonth(LocalDateTime startMonth) {
        this.startMonth = startMonth;
    }

    public LocalDateTime getEndMonth() {
        return endMonth;
    }

    public void setEndMonth(LocalDateTime endMonth) {
        this.endMonth = endMonth;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getProductName() {
        return productName != null ? productName : "商品名未設定";
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCompanyName() {
        return companyName != null ? companyName : "会社名未設定";
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getProductImgPath() {
        return productImgPath != null ? productImgPath : salesImgPath;
    }

    public void setProductImgPath(String productImgPath) {
        this.productImgPath = productImgPath;
    }

    public Integer getOriginalTaxPrice() {
        return originalTaxPrice == null ? 0 : originalTaxPrice;
    }

    public void setOriginalTaxPrice(Integer originalTaxPrice) {
        this.originalTaxPrice = originalTaxPrice;
    }

    public Integer getSaleTaxPrice() {
        if (originalTaxPrice == null) {
            return 0;
        }
        return (int) Math.floor(originalTaxPrice * (100 - getDiscountRate()) / 100.0);
    }
}