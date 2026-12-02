package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.AttributeDefinitionChange;
import com.training.assetmanagement.catalog.domain.AttributeDefinitionRules;
import com.training.assetmanagement.catalog.domain.AttributeUsage;
import com.training.assetmanagement.shared.web.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttributeEvolutionGuardImpl implements AttributeEvolutionGuard {

    private final CatalogUsageSource catalogUsageSource;

    // Câu quét là đọc không khóa đặt SAU câu khóa đầu tiên: snapshot thấy mọi tài sản đã commit
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void check(UUID assetTypeId, String attributeCode, AttributeDefinitionChange change) {
        if (!change.needsScan()) {
            return;
        }
        AttributeUsage usage = catalogUsageSource.attributeUsage(assetTypeId, attributeCode, 0,
            !change.removedOptionCodes().isEmpty());
        AttributeDefinitionRules.checkEvolution(change, usage).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }
}
