package com.training.assetmanagement.access.domain;

import java.lang.annotation.*;

// Đánh dấu record body: Thuộc đích nào, nhóm nào - FieldGroupForeignFieldPolicy đọc khi gặp trường lạ
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface FieldGroupBody {

    FinanceTarget target();

    RequestFieldGroup group();

    // Chỉ body FINANCE: Body kỹ thuật của cùng đích - tên trường của chúng là "nhóm kia"
    Class<?>[] foreignBodies() default {};
}
