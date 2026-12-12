package com.training.assetmanagement.lifecycle.repository;

import com.training.assetmanagement.lifecycle.domain.AssetMovement;
import com.training.assetmanagement.lifecycle.domain.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

// Dùng chỉ mục idx_asset_movements_asset / _batch
public interface AssetMovementRepository extends JpaRepository<AssetMovement, UUID> {

    boolean existsByAssetIdAndEventTypeNot(UUID assetId, MovementType eventType);

    boolean existsByBatchIdAndEventTypeNot(UUID batchId, MovementType eventType);

    // Lô con tách ra (BATCH_SPLIT) trỏ về lô này
    boolean existsByRelatedBatchId(UUID relatedBatchId);

    @Modifying
    @Query("DELETE FROM AssetMovement m WHERE m.assetId = :assetId AND m.eventType = :eventType")
    int deleteByAssetIdAndEventType(@Param("assetId") UUID assetId, @Param("eventType") MovementType eventType);

    @Modifying
    @Query("DELETE FROM AssetMovement m WHERE m.batchId = :batchId AND m.eventType = :eventType")
    int deleteByBatchIdAndEventType(@Param("batchId") UUID batchId, @Param("eventType") MovementType eventType);

    @Modifying
    @Query("UPDATE AssetMovement m SET m.quantity = :quantity WHERE m.batchId = :batchId AND m.eventType = :eventType")
    int updateQuantityByBatchIdAndEventType(@Param("batchId") UUID batchId, @Param("eventType") MovementType eventType,
                                            @Param("quantity") int quantity);
}
