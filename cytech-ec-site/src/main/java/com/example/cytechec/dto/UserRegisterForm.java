package com.example.cytechec.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserRegisterForm {

    @NotBlank(message = "ユーザー名を入力してください。")
    private String userName;

    @NotBlank(message = "ユーザー名（かな）を入力してください。")
    private String userNameKana;

    @NotBlank(message = "メールアドレスを入力してください。")
    @Email(message = "メールアドレスの形式が正しくありません。")
    private String email;

    @NotBlank(message = "電話番号を入力してください。")
    @Pattern(regexp = "^[0-9\\-]+$", message = "電話番号は数字とハイフンのみで入力してください。")
    @Size(min = 10, max = 13, message = "電話番号は10～13文字で入力してください。")
    private String phone;

    @NotBlank(message = "住所を入力してください。")
    private String userAddress;

    @NotBlank(message = "パスワードを入力してください。")
    @Size(min = 8, max = 100, message = "パスワードは8文字以上で入力してください。")
    private String password;

    @NotBlank(message = "確認用パスワードを入力してください。")
    private String passwordConfirm;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserNameKana() {
        return userNameKana;
    }

    public void setUserNameKana(String userNameKana) {
        this.userNameKana = userNameKana;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUserAddress() {
        return userAddress;
    }

    public void setUserAddress(String userAddress) {
        this.userAddress = userAddress;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    public void setPasswordConfirm(String passwordConfirm) {
        this.passwordConfirm = passwordConfirm;
    }

    // 既存コード互換用
    public String getName() {
        return this.userName;
    }

    public void setName(String name) {
        this.userName = name;
    }
}