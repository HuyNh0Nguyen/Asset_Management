package com.training.assetmanagement.access.service;

import com.training.assetmanagement.access.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FinanceAccessImpl implements FinanceAccess {

    @Override
    public boolean canView(ActorScope scope, FinanceTarget target, UUID anchorUnitId, boolean relationGrant) {
        return switch (FinanceFields.anchorOf(target)) {
            case ANY_SCOPE -> scope.has(Permission.ASSET_FINANCE_VIEW);
            case MANAGING_UNIT -> scope.covers(Permission.ASSET_FINANCE_VIEW, anchorUnitId);
            case REQUESTER_UNIT -> relationGrant || scope.covers(Permission.ASSET_FINANCE_VIEW, anchorUnitId);
        };
    }

    @Override
    public boolean canEdit(ActorScope scope, FinanceTarget target, UUID anchorUnitId) {
        return switch (FinanceFields.anchorOf(target)) {
            case ANY_SCOPE -> scope.has(Permission.ASSET_FINANCE_EDIT);
            case MANAGING_UNIT, REQUESTER_UNIT -> scope.covers(Permission.ASSET_FINANCE_EDIT, anchorUnitId);
        };
    }

    @Override
    public boolean canView(ActorContext actor, FinanceTarget target) {
        requireAnyScope(target);
        return actor.hasPermission(Permission.ASSET_FINANCE_VIEW);
    }

    @Override
    public boolean canEdit(ActorContext actor, FinanceTarget target) {
        requireAnyScope(target);
        return actor.hasPermission(Permission.ASSET_FINANCE_EDIT);
    }

    @Override
    public <T> Specification<T> viewableSpec(ActorScope scope, ScopeBinding<T> binding) {
        return scope.actSpec(Permission.ASSET_FINANCE_VIEW, binding);
    }

    // Đích theo đơn vị mà gọi bản không cây -> lỗi lập trình, không âm thầm trả true
    private static void requireAnyScope(FinanceTarget target) {
        if (FinanceFields.anchorOf(target) != FinanceAnchor.ANY_SCOPE) {
            throw new IllegalArgumentException("Finance target " + target + " requires an org scope");
        }
    }
}
