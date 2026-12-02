package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

// Không có API xóa - chỉ ngừng dùng. status chỉ đổi bằng CAS trong repository
@Entity
@Table(name = "attribute_definitions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AttributeDefinition extends BaseEntity {

    @Column(name = "asset_type_id", nullable = false, updatable = false)
    private UUID assetTypeId;

    // Khóa trong attributes_json - bất biến
    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "label", nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "data_type", nullable = false)
    private AttributeDataType dataType;

    @Column(name = "is_required", nullable = false)
    private boolean required;

    @Column(name = "measure_unit")
    private String measureUnit;

    // SQL NULL khi kiểu khác SELECT (ck_attribute_definitions_options)
    @Convert(converter = AttributeOptionsConverter.class)
    @Column(name = "options_json")
    private List<AttributeOption> options;

    @Column(name = "is_deadline_tracked", nullable = false)
    private boolean deadlineTracked;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private CatalogStatus status;

    private AttributeDefinition(UUID id, UUID assetTypeId, String code, AttributeDefinitionDraft draft) {
        super(id);
        this.assetTypeId = assetTypeId;
        this.code = code;
        this.status = CatalogStatus.ACTIVE;
        assign(draft);
    }

    public static AttributeDefinition create(UUID id, UUID assetTypeId, String code, AttributeDefinitionDraft draft,
                                             UUID actorId, LocalDateTime now) {
        AttributeDefinition definition = new AttributeDefinition(id, assetTypeId, code, draft);
        definition.markCreated(actorId, now);
        return definition;
    }

    // Bên gọi đã qua AttributeEvolutionGuard và tự markUpdated
    public void redefine(AttributeDefinitionDraft draft) {
        assign(draft);
    }

    // Không bao giờ null cho bên đọc
    public List<AttributeOption> optionList() {
        return options == null ? List.of() : options;
    }

    public Set<String> optionCodes() {
        return optionList().stream().map(AttributeOption::code).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public boolean isActive() {
        return status == CatalogStatus.ACTIVE;
    }

    public AttributeSpec toSpec() {
        return new AttributeSpec(code, dataType, required, optionCodes(), status);
    }

    private void assign(AttributeDefinitionDraft draft) {
        this.label = draft.label();
        this.dataType = draft.dataType();
        this.required = draft.required();
        this.measureUnit = draft.measureUnit();
        this.options = draft.options();
        this.deadlineTracked = draft.deadlineTracked();
        this.displayOrder = draft.displayOrder();
    }
}
