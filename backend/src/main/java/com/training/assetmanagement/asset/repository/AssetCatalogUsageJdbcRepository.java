package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.AssetStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

// TODO: JDBC vì entity Asset / AssetBatch tới phần 2 mới có; đổi sang JPA, cổng giữ nguyên.
// Không lọc theo trạng thái: Tài sản DISPOSED, lô đã thanh lý hết vẫn mang giá trị
@Repository
@RequiredArgsConstructor
public class AssetCatalogUsageJdbcRepository {

    // Mã thuộc tính đã qua ^[a-z][a-z0-9_]*$ (DTO + CHECK) nên ghép sau "$." không cần trích dẫn
    private static final String JSON_PATH_PREFIX = "$.";

    private static final String COUNT_ASSETS_BY_TYPE = """
        SELECT asset_type_id AS owner_id, COUNT(*) AS total FROM assets
                WHERE asset_type_id IN (:ids)
                GROUP BY asset_type_id
        """;
    private static final String COUNT_BATCHES_BY_TYPE = """
        SELECT asset_type_id AS owner_id, COUNT(*) AS total FROM asset_batches
                WHERE asset_type_id IN (:ids)
                GROUP BY asset_type_id
        """;
    private static final String COUNT_ASSETS_BY_SUPPLIER = """
        SELECT supplier_id AS owner_id, COUNT(*) AS total FROM assets
                WHERE supplier_id IN (:ids)
                GROUP BY supplier_id
        """;
    private static final String COUNT_BATCHES_BY_SUPPLIER = """
        SELECT supplier_id AS owner_id, COUNT(*) AS total FROM asset_batches
                WHERE supplier_id IN (:ids)
                GROUP BY supplier_id
        """;

    // JSON_CONTAINS_PATH: Khóa có mặt là tính, kể cả mang JSON null (bẫy JSON_EXTRACT ... IS NOT NULL)
    private static final String COUNT_ASSET_VALUES = """
        SELECT COUNT(*) FROM assets
                WHERE asset_type_id = :typeId AND JSON_CONTAINS_PATH(attributes_json, 'one', :path)
        """;
    private static final String COUNT_BATCH_VALUES = """
        SELECT COUNT(*) FROM asset_batches
                WHERE asset_type_id = :typeId AND JSON_CONTAINS_PATH(attributes_json, 'one', :path)
        """;

    // Một lượt quét cho mọi mã lựa chọn; utf8mb4_bin: Mã phân biệt hoa thường (WINDOWS khác windows)
    private static final String COUNT_OPTION_VALUES = """
        SELECT v.option_code, COUNT(*) AS total FROM (
                    SELECT CONVERT(JSON_UNQUOTE(JSON_EXTRACT(attributes_json, :path)) USING utf8mb4) COLLATE utf8mb4_bin AS option_code
                    FROM assets
                    WHERE asset_type_id = :typeId AND JSON_CONTAINS_PATH(attributes_json, 'one', :path)
                    UNION ALL
                    SELECT CONVERT(JSON_UNQUOTE(JSON_EXTRACT(attributes_json, :path)) USING utf8mb4) COLLATE utf8mb4_bin
                    FROM asset_batches
                    WHERE asset_type_id = :typeId AND JSON_CONTAINS_PATH(attributes_json, 'one', :path)
                ) v
                GROUP BY v.option_code
        """;

    private static final String SAMPLE_ASSETS = """
        SELECT id, code, name, status = :disposed AS disposed FROM assets
                WHERE asset_type_id = :typeId AND JSON_CONTAINS_PATH(attributes_json, 'one', :path)
                ORDER BY code
                LIMIT :limit
        """;
    private static final String SAMPLE_BATCHES = """
        SELECT id, code, name, disposed_quantity >= quantity AS disposed FROM asset_batches
                WHERE asset_type_id = :typeId AND JSON_CONTAINS_PATH(attributes_json, 'one', :path)
                ORDER BY code
                LIMIT :limit
        """;

    private final JdbcClient jdbcClient;

    public Map<UUID, Long> countAssetsByType(Collection<UUID> typeIds) {
        return countGrouped(COUNT_ASSETS_BY_TYPE, typeIds);
    }

    public Map<UUID, Long> countBatchesByType(Collection<UUID> typeIds) {
        return countGrouped(COUNT_BATCHES_BY_TYPE, typeIds);
    }

    public Map<UUID, Long> countAssetsBySupplier(Collection<UUID> supplierIds) {
        return countGrouped(COUNT_ASSETS_BY_SUPPLIER, supplierIds);
    }

    public Map<UUID, Long> countBatchesBySupplier(Collection<UUID> supplierIds) {
        return countGrouped(COUNT_BATCHES_BY_SUPPLIER, supplierIds);
    }

    public long countAssetValues(UUID typeId, String attributeCode) {
        return countValues(COUNT_ASSET_VALUES, typeId, attributeCode);
    }

    public long countBatchValues(UUID typeId, String attributeCode) {
        return countValues(COUNT_BATCH_VALUES, typeId, attributeCode);
    }

    public Map<String, Long> countOptionValues(UUID typeId, String attributeCode) {
        Map<String, Long> result = new HashMap<>();
        jdbcClient.sql(COUNT_BATCH_VALUES)
            .param("typeId", typeId.toString())
            .param("path", JSON_PATH_PREFIX + attributeCode)
            .query((rs, rowNum) -> Map.entry(rs.getString("option_code"), rs.getLong("total")))
            .list()
            .forEach(entry -> result.put(entry.getKey(), entry.getValue()));
        return result;
    }

    public List<AssetUsageRow> sampleAssets(UUID typeId, String attributeCode, int limit) {
        return jdbcClient.sql(SAMPLE_ASSETS)
            .param("typeId", typeId.toString())
            .param("path", JSON_PATH_PREFIX + attributeCode)
            .param("disposed", AssetStatus.DISPOSED.name())
            .param("limit", limit)
            .query(AssetCatalogUsageJdbcRepository::toRow)
            .list();
    }

    public List<AssetUsageRow> sampleBatches(UUID typeId, String attributeCode, int limit) {
        return jdbcClient.sql(SAMPLE_BATCHES)
            .param("typeId", typeId.toString())
            .param("path", JSON_PATH_PREFIX + attributeCode)
            .param("limit", limit)
            .query(AssetCatalogUsageJdbcRepository::toRow)
            .list();
    }

    // Đường dẫn JSON truyền bằng tham số, không nối chuỗi vào SQL
    private long countValues(String sql, UUID typeId, String attributeCode) {
        return jdbcClient.sql(sql)
            .param("typeId", typeId.toString())
            .param("path", JSON_PATH_PREFIX + attributeCode)
            .query(Long.class)
            .single();
    }

    // UUID truyền dạng chuỗi như AssetUnitUsageJdbcRepository
    private Map<UUID, Long> countGrouped(String sql, Collection<UUID> ids) {
        Map<UUID, Long> result = new HashMap<>();
        jdbcClient.sql(sql)
            .param("ids", ids.stream().map(UUID::toString).toList())
            .query((rs, rowNum) -> Map.entry(UUID.fromString(rs.getString("owner_id")), rs.getLong("total")))
            .list()
            .forEach(entry -> result.put(entry.getKey(), entry.getValue()));
        return result;
    }

    private static AssetUsageRow toRow(ResultSet rs, int rowNum) throws SQLException {
        return new AssetUsageRow(UUID.fromString(rs.getString("id")), rs.getString("code"),
            rs.getString("name"), rs.getBoolean("disposed"));
    }
}
