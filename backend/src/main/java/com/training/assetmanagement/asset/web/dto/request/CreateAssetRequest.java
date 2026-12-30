package com.training.assetmanagement.asset.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.asset.domain.AssetFieldFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

// Không có trường [TC] - gửi kèm -> 403 FIELD_GROUP_FORBIDDEN
@FieldGroupBody(target = FinanceTarget.ASSET, group = RequestFieldGroup.TECHNICAL)
@Schema(name = "CreateAssetRequest", description = "Register a serial asset")
public record CreateAssetRequest(
    @NotNull
    UUID assetTypeId,

    @NotBlank
    @Size(max = AssetFieldFormat.NAME_MAX_LENGTH)
    String name,

    @NotBlank
    @Size(max = AssetFieldFormat.SERIAL_MAX_LENGTH)
    String serialNumber,

    @Size(max = AssetFieldFormat.MANUFACTURER_MAX_LENGTH)
    String manufacturer,

    @NotNull
    UUID supplierId,

    LocalDate warrantyExpiryDate,

    @NotNull
    UUID managingUnitId,

    // Được rỗng; khóa là mã thuộc tính
    @NotNull
    Map<String, Object> attributes,

    @Size(max = AssetFieldFormat.NOTE_MAX_LENGTH)
    String technicalNote
) {
}
