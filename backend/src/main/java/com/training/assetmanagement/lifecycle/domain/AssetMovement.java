package com.training.assetmanagement.lifecycle.domain;

import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.asset.domain.AssetStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.domain.Persistable;

import java.time.LocalDateTime;
import java.util.UUID;

// Nhật ký biến động - chỉ ghi thêm. Ngoại lệ có ý thức: Xóa T01 khi xóa nhập nhầm,
// sửa quantity của T01 khi đổi số lượng lô trước biến động đầu tiên - cả hai qua câu lệnh riêng
@Entity
@Table(name = "asset_movements")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetMovement implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "asset_id", updatable = false)
    private UUID assetId;

    @Column(name = "batch_id", updatable = false)
    private UUID batchId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "event_type", nullable = false, updatable = false)
    private MovementType eventType;

    // NULL chỉ ở dòng khai sinh
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "from_status", updatable = false)
    private AssetStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "to_status", nullable = false, updatable = false)
    private AssetStatus toStatus;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "allocation_id", updatable = false)
    private UUID allocationId;

    @Column(name = "maintenance_ticket_id", updatable = false)
    private UUID maintenanceTicketId;

    @Column(name = "request_id", updatable = false)
    private UUID requestId;

    @Column(name = "related_batch_id", updatable = false)
    private UUID relatedBatchId;

    @Column(name = "from_unit_id", updatable = false)
    private UUID fromUnitId;

    @Column(name = "to_unit_id", updatable = false)
    private UUID toUnitId;

    @Column(name = "note", updatable = false)
    private String note;

    @Column(name = "created_by", nullable = false, updatable = false)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Id do ứng dụng sinh: save() gọi persist, không SELECT trước
    @Transient
    @Getter(AccessLevel.NONE)
    private boolean fresh = true;

    // T01: NULL -> AVAILABLE (ck_asset_movements_transition)
    public static AssetMovement birth(UUID id, AssetKind kind, UUID targetId, int quantity, UUID actorId,
                                      LocalDateTime now) {
        AssetMovement movement = new AssetMovement();
        movement.id = id;
        if (kind == AssetKind.ASSET) {
            movement.assetId = targetId;
        } else {
            movement.batchId = targetId;
        }
        movement.eventType = MovementType.T01;
        movement.toStatus = AssetStatus.AVAILABLE;
        movement.quantity = quantity;
        movement.createdBy = actorId;
        movement.createdAt = now;
        return movement;
    }

    @Override
    public boolean isNew() {
        return fresh;
    }

    @PostLoad
    @PostPersist
    void markPersisted() {
        this.fresh = false;
    }
}
