package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

// Hai cột [TC] reference_unit_price, default_depreciation_months chưa ánh xạ 0 để NULL.
// status chỉ đổi bằng CAS trong AssetTypeRepository - không có setter
@Entity
@Table(name = "asset_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetType extends BaseEntity {

    // Tiền tố mã tài sản (LAP-2026-00042) - bất biến
    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tracking_mode", nullable = false)
    private TrackingMode trackingMode;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private CatalogStatus status;

    private AssetType(UUID id, String code, AssetTypeDraft draft) {
        super(id);
        this.code = code;
        this.status = CatalogStatus.ACTIVE;
        assign(draft);
    }

    public static AssetType create(UUID id, String code, AssetTypeDraft draft, UUID actorId, LocalDateTime now) {
        AssetType type = new AssetType(id, code, draft);
        type.markCreated(actorId, now);
        return type;
    }

    public void update(AssetTypeDraft draft) {
        assign(draft);
    }

    public boolean isActive() {
        return status == CatalogStatus.ACTIVE;
    }

    private void assign(AssetTypeDraft draft) {
        this.name = draft.name();
        this.description = draft.description();
        this.trackingMode = draft.trackingMode();
    }
}
