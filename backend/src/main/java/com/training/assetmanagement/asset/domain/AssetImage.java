package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

// TODO: Ảnh tài sản / lô - phần này chỉ đọc image_file_id khi xóa nhập nhầm; phần 4 dùng tiếp
@Entity
@Table(name = "asset_images")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetImage extends BaseEntity {

    @Column(name = "asset_id", updatable = false)
    private UUID assetId;

    @Column(name = "batch_id", updatable = false)
    private UUID batchId;

    @Column(name = "image_file_id", nullable = false, updatable = false)
    private UUID imageFileId;

    @Column(name = "is_primary", nullable = false)
    private boolean primary;
}
