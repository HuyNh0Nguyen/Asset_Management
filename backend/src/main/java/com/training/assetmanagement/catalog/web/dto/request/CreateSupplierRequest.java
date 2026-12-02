package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.catalog.domain.CatalogFieldFormat;
import com.training.assetmanagement.shared.web.CodeFormat;
import com.training.assetmanagement.shared.web.ContactFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Trường tùy chọn rỗng -> null ở SupplierProfile
@Schema(name = "CreateSupplierRequest", description = "Request to create a supplier")
public record CreateSupplierRequest(
    @NotBlank
    @Size(max = CodeFormat.CODE_MAX_LENGTH)
    @Pattern(regexp = CodeFormat.PATTERN)
    String code,

    @NotBlank
    @Size(max = CodeFormat.NAME_MAX_LENGTH)
    String name,

    @Pattern(regexp = CatalogFieldFormat.TAX_CODE_PATTERN)
    String taxCode,

    @Size(max = CodeFormat.NAME_MAX_LENGTH)
    String contactName,

    @Pattern(regexp = ContactFormat.PHONE_PATTERN)
    String phoneNumber,

    @Email
    @Size(max = ContactFormat.EMAIL_MAX_LENGTH)
    String email,

    @Size(max = CodeFormat.DESCRIPTION_MAX_LENGTH)
    String address
) {
}
