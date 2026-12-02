package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

// status chỉ đổi bằng CAS trong SupplierRepository
@Entity
@Table(name = "suppliers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Supplier extends BaseEntity {

    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "tax_code")
    private String taxCode;

    @Column(name = "contact_name")
    private String contactName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "address")
    private String address;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private CatalogStatus status;

    private Supplier(UUID id, String code, SupplierProfile profile) {
        super(id);
        this.code = code;
        this.status = CatalogStatus.ACTIVE;
        assign(profile);
    }

    public static Supplier create(UUID id, String code, SupplierProfile profile, UUID actorId, LocalDateTime now) {
        Supplier supplier = new Supplier(id, code, profile);
        supplier.markCreated(actorId, now);
        return supplier;
    }

    // Bên gọi tự markUpdated
    public void update(SupplierProfile profile) {
        assign(profile);
    }

    public boolean isActive() {
        return status == CatalogStatus.ACTIVE;
    }

    private void assign(SupplierProfile profile) {
        this.name = profile.name();
        this.taxCode = profile.taxCode();
        this.contactName = profile.contactName();
        this.phoneNumber = profile.phoneNumber();
        this.email = profile.email();
        this.address = profile.address();
    }
}
