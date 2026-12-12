package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.AssetImage;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

// Phần này chỉ đọc id tệp ảnh khi xóa nhập nhầm
public interface AssetImageRepository extends Repository<AssetImage, UUID> {

    @Query("SELECT i.imageFileId FROM AssetImage i WHERE i.assetId = :assetId")
    List<UUID> findImageFileIdsByAssetId(@Param("assetId") UUID assetId);

    @Query("SELECT i.imageFileId FROM AssetImage i WHERE i.batchId = :batchId")
    List<UUID> findImageFileIdsByBatchId(@Param("batchId") UUID batchId);
}
