package com.training.assetmanagement.asset.web;

import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.service.AssetDeletionService;
import com.training.assetmanagement.asset.service.AssetFinanceService;
import com.training.assetmanagement.asset.service.BatchQueryService;
import com.training.assetmanagement.asset.service.BatchService;
import com.training.assetmanagement.asset.web.dto.request.CreateBatchRequest;
import com.training.assetmanagement.asset.web.dto.request.UpdateBatchFinanceRequest;
import com.training.assetmanagement.asset.web.dto.request.UpdateBatchRequest;
import com.training.assetmanagement.asset.web.dto.response.BatchDetailResponse;
import com.training.assetmanagement.asset.web.dto.response.BatchGroupResponse;
import com.training.assetmanagement.asset.web.mapper.AssetResponseMapper;
import com.training.assetmanagement.shared.web.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPath.BATCHES)
@Tag(name = ApiTag.ASSETS)
@RequiredArgsConstructor
public class BatchController {

    private final BatchQueryService batchQueryService;
    private final BatchService batchService;
    private final AssetDeletionService assetDeletionService;
    private final AssetFinanceService assetFinanceService;

    // Phân trang theo nhóm; sort: name | quantity | availableQuantity | latestCreatedAt; mặc định name tăng dần.
    // financeRecorded lọc từng lô trước khi gộp, cần ASSET_FINANCE_VIEW
    @GetMapping
    @PreAuthorize(ApiAuthority.ASSET_VIEW)
    @Operation(operationId = "listBatchGroups", summary = "Stock grouped by asset type and batch name")
    public PageResponse<BatchGroupResponse> list(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) UUID assetTypeId,
        @RequestParam(required = false) AssetStatus status,
        @RequestParam(required = false) UUID managingUnitId,
        @RequestParam(required = false) UUID supplierId,
        @RequestParam(name = AssetQueryParam.ATTR, required = false) List<String> attr,
        @RequestParam(name = AssetQueryParam.FINANCE_RECORDED, required = false) Boolean financeRecorded,
        @ParameterObject @PageableDefault(size = PageDefaults.DEFAULT_SIZE) Pageable pageable
    ) {
        BatchFilter filter = new BatchFilter(q, assetTypeId, status, managingUnitId, supplierId,
            AttributeCriterion.parseAll(attr), financeRecorded);
        return PageResponse.from(batchQueryService.listGroups(filter, pageable), AssetResponseMapper::toGroup);
    }

    @GetMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.ASSET_VIEW)
    @Operation(operationId = "getBatch", summary = "Get a batch")
    public BatchDetailResponse get(@PathVariable UUID id) {
        return AssetResponseMapper.toBatchDetail(batchQueryService.get(id));
    }

    @PostMapping
    @PreAuthorize(ApiAuthority.ASSET_CREATE)
    @Operation(operationId = "createBatch", summary = "Register a quantity batch")
    public BatchDetailResponse create(@Valid @RequestBody CreateBatchRequest request) {
        BatchInput input = BatchInput.of(request.name(), request.quantity(), request.supplierId(), request.location(),
            request.attributes(), request.technicalNote());
        return AssetResponseMapper.toBatchDetail(
            batchService.create(request.assetTypeId(), request.managingUnitId(), input)
        );
    }

    @PutMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.ASSET_TECH_EDIT)
    @Operation(operationId = "updateBatch", summary = "Replace technical fields of a batch")
    public BatchDetailResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateBatchRequest request) {
        BatchInput input = BatchInput.of(request.name(), request.quantity(), request.supplierId(), request.location(),
            request.attributes(), request.technicalNote());
        return AssetResponseMapper.toBatchDetail(batchService.update(id, input));
    }

    @PutMapping(ApiPath.FINANCE)
    @PreAuthorize(ApiAuthority.ASSET_FINANCE_EDIT)
    @Operation(operationId = "updateBatchFinance", summary = "Record or revise the finance group of a batch")
    public BatchDetailResponse updateFinance(@PathVariable UUID id,
                                             @Valid @RequestBody UpdateBatchFinanceRequest request) {
        FinanceInput input = FinanceInput.of(request.unitCost(), request.depreciationStartDate(),
            request.depreciationMonths(), request.invoiceNumber());
        return AssetResponseMapper.toBatchDetail(assetFinanceService.updateBatch(id, input));
    }

    @DeleteMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.ASSET_CREATE)
    @Operation(operationId = "deleteBatch", summary = "Delete a mistakenly registered batch")
    public void delete(@PathVariable UUID id) {
        assetDeletionService.deleteBatch(id);
    }
}
