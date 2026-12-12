package com.training.assetmanagement.lifecycle.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

// Chỉ đọc: Cấp phát ⨝ người giữ - nguồn vị từ "đơn vị sử dụng" / SELF. Lọc OPEN bằng hằng enum ở truy vấn.
// TODO: Phase 7 dựng entity Allocation đầy đủ thì giữ hoặc thay lớp này - cổng AssetHoldingSource giữ nguyên
@Entity
@Immutable
@Subselect("""
    SELECT al.id, al.asset_id, al.batch_id, al.holder_id, u.org_unit_id AS holder_unit_id, al.status
    FROM allocations al
    JOIN users u ON u.id = al.holder_id
    """)
@Synchronize({"allocations", "users"})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AllocationHolding {

    @Id
    private UUID id;

    @Column(name = "asset_id")
    private UUID assetId;

    @Column(name = "batch_id")
    private UUID batchId;

    @Column(name = "holder_id")
    private UUID holderId;

    @Column(name = "holder_unit_id")
    private UUID holderUnitId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status")
    private AllocationStatus status;
}
