package com.example.cytechec.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.cytechec.entity.Product;
import com.example.cytechec.entity.SaleItem;
import com.example.cytechec.repository.SaleItemRepository;

@Service
public class SaleItemService {

    private final SaleItemRepository saleItemRepository;
    private final ProductService productService;

    public SaleItemService(SaleItemRepository saleItemRepository, ProductService productService) {
        this.saleItemRepository = saleItemRepository;
        this.productService = productService;
    }

    public List<SaleItem> findActiveSales() {
        LocalDateTime now = LocalDateTime.now();

        return saleItemRepository.findAllByOrderByStartMonthDesc()
                .stream()
                .filter(saleItem -> isActive(now, saleItem))
                .map(this::enrichOne)
                .collect(Collectors.toList());
    }

    private boolean isActive(LocalDateTime now, SaleItem saleItem) {
        boolean afterStart = saleItem.getStartMonth() == null || !now.isBefore(saleItem.getStartMonth());
        boolean beforeEnd = saleItem.getEndMonth() == null || !now.isAfter(saleItem.getEndMonth());
        return afterStart && beforeEnd;
    }

    private SaleItem enrichOne(SaleItem saleItem) {
        Product product = productService.findById(saleItem.getProductId());

        if (product != null) {
            saleItem.setProductName(product.getProductName());
            saleItem.setCompanyName(product.getCompanyName());
            saleItem.setProductImgPath(product.getImgPath());
            saleItem.setOriginalTaxPrice(product.getTaxPrice());
        }

        return saleItem;
    }
}