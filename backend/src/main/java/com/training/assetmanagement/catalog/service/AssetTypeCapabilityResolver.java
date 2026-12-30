package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.domain.ActorContext;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.FinanceAccess;
import com.training.assetmanagement.catalog.domain.AssetTypeCapabilities;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Một chỗ quyết định năng lực trên loại: CATALOG_MANAGE cho hành động cũ, tài chính qua FinanceAccess (không nạp cây)
@Component
@RequiredArgsConstructor
public class AssetTypeCapabilityResolver {

    private final FinanceAccess financeAccess;

    public AssetTypeCapabilities resolve(ActorContext actor) {
        return new AssetTypeCapabilities(actor.hasPermission(Permission.CATALOG_MANAGE),
            canViewFinance(actor) && financeAccess.canEdit(actor, FinanceTarget.ASSET_TYPE));
    }

    // ANY_SCOPE: Hoặc mọi dòng có finance, hoặc không dòng nào
    public boolean canViewFinance(ActorContext actor) {
        return financeAccess.canView(actor, FinanceTarget.ASSET_TYPE);
    }
}
