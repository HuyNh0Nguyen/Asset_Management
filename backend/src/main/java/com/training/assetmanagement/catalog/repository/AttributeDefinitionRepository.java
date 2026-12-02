package com.training.assetmanagement.catalog.repository;

import com.training.assetmanagement.catalog.domain.AttributeDefinition;
import com.training.assetmanagement.catalog.domain.CatalogStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Không khóa dòng định nghĩa riêng - đã được khóa dòng loại bảo vệ
public interface AttributeDefinitionRepository extends JpaRepository<AttributeDefinition, UUID> {

    List<AttributeDefinition> findByAssetTypeIdOrderByDisplayOrderAscIdAsc(UUID assetTypeId);

    // Thuộc tính không thuộc loại cũng là 404
    Optional<AttributeDefinition> findByIdAndAssetTypeId(UUID id, UUID assetTypeId);

    long countByAssetTypeIdAndStatus(UUID assetTypeId, CatalogStatus status);

    @Query("""
        SELECT NEW com.training.assetmanagement.catalog.repository.AttributeCountRow(d.assetTypeId, COUNT(d))
        FROM AttributeDefinition d
        WHERE d.status = :status
        GROUP BY d.assetTypeId
        """)
    List<AttributeCountRow> countByStatusGroupByAssetType(@Param("status") CatalogStatus status);

    // Bản chụp Audit khi xóa loại
    @Query("SELECT d.code FROM AttributeDefinition d WHERE d.assetTypeId = :assetTypeId ORDER BY d.displayOrder, d.id")
    List<String> findCodesByAssetTypeId(@Param("assetTypeId") UUID assetTypeId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        UPDATE AttributeDefinition d
        SET d.status = :to, d.updatedBy = :actorId, d.updatedAt = :now
        WHERE d.id = :id AND d.status = :from
        """)
    int updateStatus(@Param("id") UUID id,
                     @Param("from") CatalogStatus from,
                     @Param("to") CatalogStatus to,
                     @Param("actorId") UUID actorId,
                     @Param("now") LocalDateTime now);
}
