package com.training.assetmanagement.catalog.repository;

import com.training.assetmanagement.catalog.domain.CatalogStatus;
import com.training.assetmanagement.catalog.domain.Supplier;
import com.training.assetmanagement.catalog.domain.SupplierOption;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID>, JpaSpecificationExecutor<Supplier> {

    // Trọn danh sách rút gọn cho bộ chọn
    @Query("""
        SELECT NEW com.training.assetmanagement.catalog.domain.SupplierOption(s.id, s.code, s.name, s.status)
        FROM Supplier s
        ORDER BY s.name
        """)
    List<SupplierOption> findAllOptions();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Supplier s WHERE s.id = :id")
    Optional<Supplier> findByIdForUpdate(@Param("id") UUID id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        UPDATE Supplier s
        SET s.status = :to, s.updatedBy = :actorId, s.updatedAt = :now
        WHERE s.id = :id AND s.status = :from
        """)
    int updateStatus(@Param("id") UUID id,
                     @Param("from") CatalogStatus from,
                     @Param("to") CatalogStatus to,
                     @Param("actorId") UUID actorId,
                     @Param("now") LocalDateTime now);
}
