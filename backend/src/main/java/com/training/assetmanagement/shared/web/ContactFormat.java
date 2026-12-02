package com.training.assetmanagement.shared.web;

// Định dạng liên hệ dùng chung: người dùng, nhà cung cấp
// Chuyển từ user/domain/UserFieldFormat - DTO của catalog không được phụ thuộc user.domain
public final class ContactFormat {

    public static final String PHONE_PATTERN = "^(0|\\+84)[0-9]{9,10}$";
    public static final int EMAIL_MAX_LENGTH = 255;

    private ContactFormat() {}
}
