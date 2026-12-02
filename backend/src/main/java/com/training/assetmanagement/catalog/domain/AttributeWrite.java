package com.training.assetmanagement.catalog.domain;

import java.util.List;
import java.util.Map;

// values: attributes_json sẽ ghi - không bao giờ chứa null
public record AttributeWrite(Map<String, Object> values, List<AttributeViolation> violations) {

    public boolean valid() {
        return violations.isEmpty();
    }
}
