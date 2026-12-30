package com.training.assetmanagement.shared.web;

// SPI: shared không phụ thuộc miền (ArchitectureTest luật 3) nên handler hỏi qua cổng này - access hiện thực
public interface ForeignFieldPolicy {

    // Trường lạ thuộc nhóm KIA của cùng đích -> 403 FIELD_GROUP_FORBIDDEN thay vì 400 UNKNOWN_FIELD
    boolean isForeignGroupField(Class<?> body, String property);
}
