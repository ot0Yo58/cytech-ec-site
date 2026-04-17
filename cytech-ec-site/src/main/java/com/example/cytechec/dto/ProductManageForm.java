package com.example.cytechec.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

public class ProductManageForm {

    @NotBlank(message = "商品名を入力してください。")
    @Size(max = 255, message = "商品名は255文字以内で入力してください。")
    private String productName;

    @NotNull(message = "価格を入力してください。")
    @Min(value = 1, message = "価格は1円以上で入力してください。")
    private Integer price;

    @NotNull(message = "在庫数を入力してください。")
    @Min(value = 0, message = "在庫数は0以上で入力してください。")
    private Integer stock;

    @NotBlank(message = "商品説明を入力してください。")
    private String comment;

    @Size(max = 255, message = "商品画像パスは255文字以内で設定してください。")
    private String imgPath;

    private String currentImgPath;

    private MultipartFile imageFile;

    @NotNull(message = "メーカーを選択してください。")
    private Integer companyId;

    private Integer categoryId;

    @NotNull(message = "税込設定を選択してください。")
    private Integer includeTax;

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

    public String getCurrentImgPath() {
        return currentImgPath;
    }

    public void setCurrentImgPath(String currentImgPath) {
        this.currentImgPath = currentImgPath;
    }

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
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