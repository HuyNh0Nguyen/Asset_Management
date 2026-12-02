package com.training.assetmanagement.catalog.repository;

import com.training.assetmanagement.catalog.domain.AssetType;
import com.training.assetmanagement.catalog.domain.CatalogStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetTypeRepository extends JpaRepository<AssetType, UUID> {

    List<AssetType> findAllByOrderByNameAsc();

    List<AssetType> findByStatusOrderByNameAsc(CatalogStatus status);

    // Câu đầu tiên của mọi lệnh ghi loại / thuộc tính (D3)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM AssetType t WHERE t.id = :id")
    Optional<AssetType> findByIdForUpdate(@Param("id") UUID id);

    // Đường ghi tài sản / lô khóa đọc cùng dòng (CatalogLookupService)
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT t FROM AssetType t WHERE t.id = :id")
    Optional<AssetType> findByIdForShare(@Param("id") UUID id);

    // CAS đổi trạng thái: 0 dòng = đã bị đổi ở nơi khác -> 409
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        UPDATE AssetType t
        SET t.status = :to, t.updatedBy = :actorId, t.updatedAt = :now
        WHERE t.id = :id AND t.status = :from
        """)
    int updateStatus(@Param("id") UUID id,
                     @Param("from") CatalogStatus from,
                     @Param("to") CatalogStatus to,
                     @Param("actorId") UUID actorId,
                     @Param("now") LocalDateTime now);
}
