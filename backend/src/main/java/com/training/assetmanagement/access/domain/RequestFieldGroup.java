package com.training.assetmanagement.access.domain;

// Nhóm trường của một body yêu cầu: Mỗi endpoint chỉ nhận một nhóm
public enum RequestFieldGroup {
    // Định danh + Kỹ thuật: ASSET_TECH_EDIT / CATALOG_MANAGE
    TECHNICAL,
    // Tài chính [TC]: ASSET_FINANCE_EDIT
    FINANCE
}
