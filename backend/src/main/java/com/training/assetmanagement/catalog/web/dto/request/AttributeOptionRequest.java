package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.shared.web.CodeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Mã lựa chọn dùng CodeFormat.PATTERN
@Schema(name = "AttributeOptionRequest", description = "A selectable option of a SELECT attribute")
public record AttributeOptionRequest(
    @NotBlank
    @Size(max = CodeFormat.CODE_MAX_LENGTH)
    @Pattern(regexp = CodeFormat.PATTERN)
    String code,

    @NotBlank
    @Size(max = CodeFormat.NAME_MAX_LENGTH)
    String label
) {
}
