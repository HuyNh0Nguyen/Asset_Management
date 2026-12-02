package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.repository.AssetCatalogUsageJdbcRepository;
import com.training.assetmanagement.catalog.domain.AttributeHolder;
import com.training.assetmanagement.catalog.domain.AttributeHolderKind;
import com.training.assetmanagement.catalog.domain.AttributeUsage;
import com.training.assetmanagement.catalog.domain.CatalogUsage;
import com.training.assetmanagement.catalog.service.CatalogUsageSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Stream;

// Chỉ tiêm repository của asset - không tiêm service của catalog, tránh vòng bean
@Service
@RequiredArgsConstructor
public class AssetCatalogUsageSource implements CatalogUsageSource {

    private final AssetCatalogUsageJdbcRepository usageRepository;

    // Hai câu GROUP BY, không phụ thuộc số loại
    @Override
    @Transactional(readOnly = true)
    public Map<UUID, CatalogUsage> usageByType(Collection<UUID> typeIds) {
        if (typeIds.isEmpty()) {
            return Map.of();
        }
        return combine(usageRepository.countAssetsByType(typeIds), usageRepository.countBatchesByType(typeIds));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, CatalogUsage> usageBySupplier(Collection<UUID> supplierIds) {
        if (supplierIds.isEmpty()) {
            return Map.of();
        }
        return combine(usageRepository.countAssetsBySupplier(supplierIds), usageRepository.countBatchesBySupplier(supplierIds));
    }

    // Không ai mang giá trị -> bỏ qua câu đếm lựa chọn và lấy mẫu
    @Override
    @Transactional(readOnly = true)
    public AttributeUsage attributeUsage(UUID typeId, String attributeCode, int sampleLimit, boolean countOptions) {
        long valueCount = usageRepository.countAssetValues(typeId, attributeCode)
            + usageRepository.countBatchValues(typeId, attributeCode);
        if (valueCount == 0) {
            return AttributeUsage.NONE;
        }
        Map<String, Long> optionCounts = countOptions ? usageRepository.countOptionValues(typeId, attributeCode) : Map.of();
        List<AttributeHolder> samples = sampleLimit > 0 ? samples(typeId, attributeCode, sampleLimit) : List.of();
        return new AttributeUsage(valueCount, samples, optionCounts);
    }

    // Lấy tối đa limit mỗi bảng, trộn theo mã rồi cắt
    private List<AttributeHolder> samples(UUID typeId, String attributeCode, int limit) {
        Stream<AttributeHolder> assets = usageRepository.sampleAssets(typeId, attributeCode, limit).stream()
            .map(row -> new AttributeHolder(AttributeHolderKind.ASSET, row.code(), row.name(), row.disposed()));
        Stream<AttributeHolder> batches = usageRepository.sampleBatches(typeId, attributeCode, limit).stream()
            .map(row -> new AttributeHolder(AttributeHolderKind.BATCH, row.code(), row.name(), row.disposed()));
        return Stream.concat(assets, batches)
            .sorted(Comparator.comparing(AttributeHolder::code))
            .limit(limit)
            .toList();
    }

    private static Map<UUID, CatalogUsage> combine(Map<UUID, Long> assetCounts, Map<UUID, Long> batchCounts) {
        Set<UUID> ids = new HashSet<>(assetCounts.keySet());
        ids.addAll(batchCounts.keySet());
        Map<UUID, CatalogUsage> result = new HashMap<>();
        ids.forEach(id -> result.put(id, new CatalogUsage(assetCounts.getOrDefault(id, 0L), batchCounts.getOrDefault(id, 0L))));
        return result;
    }
}
