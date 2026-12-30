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

// status chỉ đổi bằng CAS trong AssetTypeRepository; hai cột [TC] chỉ đổi qua reviseFinance - không có setter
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

    // [TC] - NULL = loại chưa mở đề xuất; loại mới tạo luôn NULL
    @Column(name = "reference_unit_price")
    private Long referenceUnitPrice;

    // [TC] - gợi ý điền sẵn khi ghi nhận tài chính tài sản / lô, không phải fallback của server
    @Column(name = "default_depreciation_months")
    private Integer defaultDepreciationMonths;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private CatalogStatus status;

    // Thay trọn hai trường [TC]; bên gọi markUpdated
    public void reviseFinance(Long referenceUnitPrice, Integer defaultDepreciationMonths) {
        this.referenceUnitPrice = referenceUnitPrice;
        this.defaultDepreciationMonths = defaultDepreciationMonths;
    }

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
