package com.training.assetmanagement.lifecycle.repository;

import com.training.assetmanagement.lifecycle.domain.AllocationHolding;
import com.training.assetmanagement.lifecycle.domain.AllocationStatus;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.UUID;

// Chỉ đọc
public interface AllocationHoldingRepository extends Repository<AllocationHolding, UUID> {

    List<AllocationHolding> findByAssetIdAndStatus(UUID assetId, AllocationStatus status);

    List<AllocationHolding> findByBatchIdAndStatus(UUID batchId, AllocationStatus status);
}
