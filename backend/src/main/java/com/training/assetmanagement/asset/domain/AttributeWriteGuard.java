package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.catalog.domain.AttributeWrite;
import com.training.assetmanagement.shared.web.FieldErrorDetail;
import com.training.assetmanagement.shared.web.FieldValidationException;

import java.util.Map;

// Có vi phạm -> 400, field = attributes.<mã>, message = mã lý do
public final class AttributeWriteGuard {

    private static final String FIELD_PREFIX = "attributes.";

    public static Map<String, Object> require(AttributeWrite write) {
        if (!write.valid()) {
            throw new FieldValidationException(write.violations().stream()
                .map(violation -> new FieldErrorDetail(FIELD_PREFIX + violation.attributeCode(), violation.reason().name()))
                .toList());
        }
        return write.values();
    }

    private AttributeWriteGuard() {}
}
