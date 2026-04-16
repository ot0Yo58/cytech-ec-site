package com.example.cytechec.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CartAddForm {

    @NotNull
    private Integer productId;

    @NotNull(message = "数量を選択してください。")
    @Min(value = 1, message = "数量は1以上を指定してください。")
    private Integer quantity;

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity == null ? 1 : quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}