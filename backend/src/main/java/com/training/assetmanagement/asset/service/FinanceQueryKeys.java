package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.FinanceFields;
import com.training.assetmanagement.access.domain.FinanceTarget;
import org.springframework.data.domain.Sort;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

// Khóa mà một yêu cầu danh sách chạm tới: Tham số lọc [TC] + thuộc tính sort
final class FinanceQueryKeys {

    static Set<String> of(Set<String> filterKeys, Sort sort) {
        Set<String> keys = new HashSet<>(filterKeys);
        sort.forEach(order -> keys.add(order.getProperty()));
        return keys;
    }

    static boolean touches(FinanceTarget target, Collection<String> keys) {
        return keys.stream().anyMatch(key -> FinanceFields.isFinance(target, key));
    }

    private FinanceQueryKeys() {}
}
