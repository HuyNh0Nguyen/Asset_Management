package com.training.assetmanagement.asset.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AssetConstraint {

    // Duy nhất trong loại, tính cả DISPOSED: collation _ci -> AB12 trùng ab12
    UK_ASSETS_TYPE_SERIAL("uk_assets_type_serial");

    private final String constraintName;
}
