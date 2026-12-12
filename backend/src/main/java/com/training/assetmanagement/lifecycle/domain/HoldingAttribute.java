package com.training.assetmanagement.lifecycle.domain;

import com.training.assetmanagement.asset.domain.AssetKind;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

// Tên thuộc tính JPA của AllocationHolding
@Getter
@RequiredArgsConstructor
public enum HoldingAttribute {

    ASSET_ID("assetId"),
    BATCH_ID("batchId"),
    HOLDER_ID("holderId"),
    HOLDER_UNIT_ID("holderUnitId"),
    STATUS("status");

    private final String path;

    public static HoldingAttribute targetOf(AssetKind kind) {
        return kind == AssetKind.ASSET ? ASSET_ID : BATCH_ID;
    }
}
