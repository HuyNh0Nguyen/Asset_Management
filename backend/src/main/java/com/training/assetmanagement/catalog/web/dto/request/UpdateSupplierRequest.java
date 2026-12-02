package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.catalog.domain.CatalogFieldFormat;
import com.training.assetmanagement.shared.web.CodeFormat;
import com.training.assetmanagement.shared.web.ContactFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Không có code: Gửi lên -> 400 UNKNOWN_FIELD
@Schema(name = "UpdateSupplierRequest", description = "Request to update a supplier")
public record UpdateSupplierRequest(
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
