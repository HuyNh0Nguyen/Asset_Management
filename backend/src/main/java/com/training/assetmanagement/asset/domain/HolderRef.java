package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

// Người đang giữ (cấp phát OPEN) + đơn vị của họ - dựng ScopeTarget ở đường ghi
@Schema(name = "HolderRef", description = "Reference to the current holder of an asset or batch, including their unit")
public record HolderRef(UUID userId, UUID unitId) {

    public static Set<UUID> unitIds(Set<HolderRef> holders) {
        return holders.stream().map(HolderRef::unitId).collect(Collectors.toUnmodifiableSet());
    }

    public static Set<UUID> userIds(Set<HolderRef> holders) {
        return holders.stream().map(HolderRef::userId).collect(Collectors.toUnmodifiableSet());
    }
}
