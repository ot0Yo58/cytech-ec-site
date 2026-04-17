package com.example.cytechec.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductForm {

    private Integer id;

    @NotBlank(message = "商品名を入力してください。")
    @Size(max = 100, message = "商品名は100文字以内で入力してください。")
    private String productName;

    @NotNull(message = "価格を入力してください。")
    @Min(value = 1, message = "価格は1以上で入力してください。")
    private Integer price;

    @NotNull(message = "在庫数を入力してください。")
    @Min(value = 0, message = "在庫数は0以上で入力してください。")
    private Integer stock;

    @NotBlank(message = "商品説明を入力してください。")
    @Size(max = 1000, message = "商品説明は1000文字以内で入力してください。")
    private String comment;

    @NotBlank(message = "画像パスを入力してください。")
    @Size(max = 255, message = "画像パスは255文字以内で入力してください。")
    private String imgPath;

    @NotNull(message = "会社を選択してください。")
    private Integer companyId;

    @NotNull(message = "カテゴリーを選択してください。")
    private Integer categoryId;

    @NotNull(message = "税込フラグを選択してください。")
    @Min(value = 0, message = "税込フラグが不正です。")
    @Max(value = 1, message = "税込フラグが不正です。")
    private Integer includeTax;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getImgPath() {
        return imgPath;
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getIncludeTax() {
        return includeTax;
    }

    public void setIncludeTax(Integer includeTax) {
        this.includeTax = includeTax;
    }
}