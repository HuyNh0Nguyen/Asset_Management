package com.training.assetmanagement.lifecycle.service;

import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.asset.service.AssetMovementLog;
import com.training.assetmanagement.lifecycle.domain.AssetMovement;
import com.training.assetmanagement.lifecycle.domain.MovementType;
import com.training.assetmanagement.lifecycle.repository.AssetMovementRepository;
import com.training.assetmanagement.shared.persistence.UuidV7;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

// Chỉ tiêm repository của lifecycle - không vòng bean với asset
@Service
@RequiredArgsConstructor
public class LifecycleAssetMovementLog implements AssetMovementLog {

    private final AssetMovementRepository assetMovementRepository;
    private final Clock clock;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordBirth(AssetKind kind, UUID targetId, int quantity, UUID actorId, LocalDateTime now) {
        assetMovementRepository.save(AssetMovement.birth(UuidV7.generate(clock), kind, targetId, quantity, actorId, now));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasMovementsBeyondBirth(AssetKind kind, UUID targetId) {
        if (kind == AssetKind.ASSET) {
            return assetMovementRepository.existsByAssetIdAndEventTypeNot(targetId, MovementType.T01);
        }
        return assetMovementRepository.existsByBatchIdAndEventTypeNot(targetId, MovementType.T01)
            || assetMovementRepository.existsByRelatedBatchId(targetId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteBirth(AssetKind kind, UUID targetId) {
        if (kind == AssetKind.ASSET) {
            assetMovementRepository.deleteByAssetIdAndEventType(targetId, MovementType.T01);
        } else {
            assetMovementRepository.deleteByBatchIdAndEventType(targetId, MovementType.T01);
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void updateBirthQuantity(UUID batchId, int quantity) {
        int updated = assetMovementRepository.updateQuantityByBatchIdAndEventType(batchId, MovementType.T01, quantity);
        if (updated != 1) {
            throw new IllegalStateException("Batch " + batchId + " has " + updated + " birth movements");
        }
    }
}
