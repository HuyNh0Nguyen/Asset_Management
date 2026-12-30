package com.training.assetmanagement.catalog.web.mapper;

import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.web.dto.request.*;
import com.training.assetmanagement.catalog.web.dto.response.*;

import java.util.List;

// Request -> dữ liệu lệnh miền; view miền -> response
public final class CatalogResponseMapper {

    public static AssetTypeDraft toDraft(CreateAssetTypeRequest request) {
        return new AssetTypeDraft(request.name(), request.description(), request.trackingMode());
    }

    public static AssetTypeDraft toDraft(UpdateAssetTypeRequest request) {
        return new AssetTypeDraft(request.name(), request.description(), request.trackingMode());
    }

    public static AssetTypeFinance toFinance(UpdateAssetTypeFinanceRequest request) {
        return new AssetTypeFinance(request.referenceUnitPrice(), request.defaultDepreciationMonths());
    }

    public static AttributeDefinitionDraft toDraft(AttributeDefinitionPayload payload) {
        List<AttributeOption> options = payload.options() == null
            ? null
            : payload.options().stream().map(option -> new AttributeOption(option.code(), option.label())).toList();
        return new AttributeDefinitionDraft(payload.label(), payload.dataType(), payload.required(),
            payload.measureUnit(), options, payload.deadlineTracked(), payload.displayOrder());
    }

    public static SupplierProfile toProfile(CreateSupplierRequest request) {
        return new SupplierProfile(request.name(), request.taxCode(), request.contactName(),
            request.phoneNumber(), request.email(), request.address());
    }

    public static SupplierProfile toProfile(UpdateSupplierRequest request) {
        return new SupplierProfile(request.name(), request.taxCode(), request.contactName(),
            request.phoneNumber(), request.email(), request.address());
    }

    public static AssetTypeResponse toAssetTypeResponse(AssetTypeView view) {
        AssetType type = view.type();
        return new AssetTypeResponse(type.getId(), type.getCode(), type.getName(), type.getDescription(),
            type.getTrackingMode(), type.getStatus(), view.activeAttributeCount(), toUsageResponse(view.usage()),
            view.allowedActions(), toFinanceResponse(view.finance()));
    }

    // DTO trả [] cho kiểu khác SELECT (entity giữ null)
    public static AttributeDefinitionResponse toAttributeResponse(AttributeDefinitionView view) {
        AttributeDefinition definition = view.definition();
        List<AttributeOptionResponse> options = definition.optionList().stream()
            .map(option -> new AttributeOptionResponse(option.code(), option.label()))
            .toList();
        return new AttributeDefinitionResponse(definition.getId(), definition.getCode(), definition.getLabel(),
            definition.getDataType(), definition.isRequired(), definition.getMeasureUnit(), options,
            definition.isDeadlineTracked(), definition.getDisplayOrder(), definition.getStatus(), view.allowedActions());
    }

    public static AttributeUsageResponse toAttributeUsageResponse(AttributeUsageView view) {
        List<AttributeHolderResponse> samples = view.samples().stream()
            .map(holder -> new AttributeHolderResponse(holder.kind(), holder.code(), holder.name(), holder.disposed()))
            .toList();
        List<AttributeOptionUsageResponse> options = view.options().stream()
            .map(option -> new AttributeOptionUsageResponse(option.code(), option.count(), option.removable()))
            .toList();
        return new AttributeUsageResponse(view.valueCount(), samples, view.dataTypeChangeable(), options);
    }

    public static SupplierResponse toSupplierResponse(SupplierView view) {
        Supplier supplier = view.supplier();
        return new SupplierResponse(supplier.getId(), supplier.getCode(), supplier.getName(), supplier.getTaxCode(),
            supplier.getContactName(), supplier.getPhoneNumber(), supplier.getEmail(), supplier.getAddress(),
            supplier.getStatus(), toUsageResponse(view.usage()), view.allowedActions());
    }

    public static SupplierOptionResponse toSupplierOptionResponse(SupplierOption option) {
        return new SupplierOptionResponse(option.id(), option.code(), option.name(), option.status());
    }

    // null giữ null -> văng khỏi JSON
    private static CatalogUsageResponse toUsageResponse(CatalogUsage usage) {
        return usage == null ? null : new CatalogUsageResponse(usage.assetCount(), usage.batchCount());
    }

    // null giữ null -> @JsonInclude(NON_NULL) bỏ khóa finance
    private static AssetTypeFinanceResponse toFinanceResponse(AssetTypeFinance finance) {
        return finance == null ? null
            : new AssetTypeFinanceResponse(finance.referenceUnitPrice(), finance.defaultDepreciationMonths());
    }

    private CatalogResponseMapper() {}
}
