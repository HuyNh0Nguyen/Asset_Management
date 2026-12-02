package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.catalog.domain.AttributeDataType;
import com.training.assetmanagement.catalog.domain.CatalogFieldFormat;
import com.training.assetmanagement.shared.web.CodeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

@Schema(name = "CreateAttributeDefinitionRequest", description = "Request to add an attribute definition to an asset type")
public record CreateAttributeDefinitionRequest(
    @NotBlank
    @Size(max = CatalogFieldFormat.ATTRIBUTE_CODE_MAX_LENGTH)
    @Pattern(regexp = CatalogFieldFormat.ATTRIBUTE_CODE_PATTERN)
    String code,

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
