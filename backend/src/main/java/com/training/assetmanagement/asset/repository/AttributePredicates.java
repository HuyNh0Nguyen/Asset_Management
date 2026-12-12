package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.AttributeFilterOperator;
import com.training.assetmanagement.asset.domain.AttributeFilterTerm;
import com.training.assetmanagement.shared.persistence.JsonSqlFunctions;
import com.training.assetmanagement.shared.persistence.LikePatterns;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;

// Vị từ cho một điều kiện thuộc tính động.
final class AttributePredicates {

    static Predicate of(CriteriaBuilder cb, Path<String> attributesJson, AttributeFilterTerm term) {
        Expression<String> path = cb.literal(JsonSqlFunctions.jsonPath(term.code()));
        return switch (term.dataType()) {
            case TEXT -> text(cb, cb.function(JsonSqlFunctions.JSON_TEXT_CI, String.class, attributesJson, path), term);
            case NUMBER -> cb.equal(cb.function(JsonSqlFunctions.JSON_NUMBER, BigDecimal.class, attributesJson, path),
                term.value());
            case SELECT, DATE, BOOLEAN -> cb.equal(
                cb.function(JsonSqlFunctions.JSON_CODE, String.class, attributesJson, path), term.value()
            );
        };
    }

    // TEXT: Bằng / chứa, không phân biệt hoa thường
    private static Predicate text(CriteriaBuilder cb, Expression<String> value, AttributeFilterTerm term) {
        String text = (String) term.value();
        return term.operator() == AttributeFilterOperator.CONTAINS
            ? cb.like(value, LikePatterns.contains(text), LikePatterns.ESCAPE)
            : cb.equal(value, text);
    }

    private AttributePredicates() {}
}
