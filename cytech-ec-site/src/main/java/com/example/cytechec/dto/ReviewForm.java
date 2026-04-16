package com.example.cytechec.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewForm {

    @NotNull
    private Integer productId;

    @Size(max = 100, message = "ユーザー名は100文字以内で入力してください。")
    private String dummyUserName;

    @Size(max = 255, message = "メールアドレスは255文字以内で入力してください。")
    private String email;

    @NotNull(message = "評価を選択してください。")
    @Min(value = 1, message = "評価は1～5で入力してください。")
    @Max(value = 5, message = "評価は1～5で入力してください。")
    private Integer rating;

    @Size(min = 1, max = 300, message = "コメントは1～300文字で入力してください。")
    private String comment;

    @Size(max = 255, message = "画像パスは255文字以内で入力してください。")
    private String reviewImgPath;

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getDummyUserName() {
        return dummyUserName;
    }

    public void setDummyUserName(String dummyUserName) {
        this.dummyUserName = dummyUserName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getRating() {
        return rating == null ? 5 : rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getReviewImgPath() {
        return reviewImgPath;
    }

    public void setReviewImgPath(String reviewImgPath) {
        this.reviewImgPath = reviewImgPath;
    }
}