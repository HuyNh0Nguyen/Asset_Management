package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.catalog.domain.AttributeDataType;
import com.training.assetmanagement.catalog.domain.CatalogFieldFormat;
import com.training.assetmanagement.shared.web.CodeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

// Không có code (gửi -> 400 UNKNOWN_FIELD); options là TRỌN mảng mới - mã văng = bỏ lựa chọn
@Schema(name = "UpdateAttributeDefinitionRequest", description = "Request to update an attribute definition")
public record UpdateAttributeDefinitionRequest(
    @NotBlank
    @Size(max = CodeFormat.NAME_MAX_LENGTH)
    String label,

    @NotNull
    AttributeDataType dataType,

    boolean required,

    @Size(max = CatalogFieldFormat.MEASURE_UNIT_MAX_LENGTH)
    String measureUnit,

    @Valid
    @Size(max = CatalogFieldFormat.OPTION_MAX_COUNT)
    List<AttributeOptionRequest> options,

    boolean deadlineTracked,

    @NotNull
    @PositiveOrZero
    Integer displayOrder
) implements AttributeDefinitionPayload {
}
