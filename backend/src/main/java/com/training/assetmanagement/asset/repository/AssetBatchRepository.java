package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.AssetBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AssetBatchRepository extends JpaRepository<AssetBatch, UUID>, JpaSpecificationExecutor<AssetBatch>,
        BatchGroupQueryRepository {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM AssetBatch b WHERE b.id = :id")
    Optional<AssetBatch> findByIdForUpdate(@Param("id") UUID id);

    // Mã lô gốc cho "Tách từ lô X"
    @Query("SELECT b.code FROM AssetBatch b WHERE b.id = :id")
    Optional<String> findCodeById(@Param("id") UUID id);
}
