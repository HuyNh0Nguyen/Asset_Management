package com.training.assetmanagement.catalog.domain;

// Phần sửa được của nhà cung cấp - mã truyền riêng khi tạo; trường tùy chọn rỗng -> null
public record SupplierProfile(String name, String taxCode, String contactName,
                              String phoneNumber, String email, String address) {

    public SupplierProfile {
        name = name.trim();
        taxCode = CatalogText.blankToNull(taxCode);
        contactName = CatalogText.blankToNull(contactName);
        phoneNumber = CatalogText.blankToNull(phoneNumber);
        email = CatalogText.blankToNull(email);
        address = CatalogText.blankToNull(address);
    }
}
