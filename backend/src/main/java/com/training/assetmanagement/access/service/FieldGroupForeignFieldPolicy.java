package com.training.assetmanagement.access.service;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceFields;
import com.training.assetmanagement.shared.web.ForeignFieldPolicy;
import org.springframework.stereotype.Component;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// Phân loại trường lạ của body mang @FieldGroupBody
@Component
public class FieldGroupForeignFieldPolicy implements ForeignFieldPolicy {

    // Tên record component theo lớp - đọc reflection một lần
    private final Map<Class<?>, Set<String>> componentNames = new ConcurrentHashMap<>();

    @Override
    public boolean isForeignGroupField(Class<?> body, String property) {
        FieldGroupBody marker = body.getAnnotation(FieldGroupBody.class);
        if (marker == null) {
            return false;
        }
        return switch (marker.group()) {
            // Body kỹ thuật: Mọi trường [TC] của đích, kể cả trường suy ra (residualValue...)
            case TECHNICAL -> FinanceFields.isFinance(marker.target(), property);
            // Body tài chính: Trường của body kỹ thuật cùng đích
            case FINANCE -> Arrays.stream(marker.foreignBodies())
                .anyMatch(foreign -> componentNamesOf(foreign).contains(property));
        };
    }

    private Set<String> componentNamesOf(Class<?> type) {
        return componentNames.computeIfAbsent(type, FieldGroupForeignFieldPolicy::readComponentNames);
    }

    // Tên component = khóa JSON (DTO không đổi tên bằng @JsonProperty)
    private static Set<String> readComponentNames(Class<?> type) {
        RecordComponent[] components = type.getRecordComponents();
        return components == null ? Set.of() : Arrays.stream(components)
            .map(RecordComponent::getName)
            .collect(Collectors.toUnmodifiableSet());
    }
}
