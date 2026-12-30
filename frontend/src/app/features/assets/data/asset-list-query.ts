import { DEFAULT_PAGE_SIZE, PageQuery, readPageIndex, readPageSize } from "@shared/table/server-table/page-query.model";
import { AssetColumn, AssetListTab } from "./asset-ui";
import { AssetStatus } from "@api/models";
import { AttributeCriterion, readAttrParams, toAttrParams } from "@shared/forms/attribute-filter/attribute-filter.model";
import { ParamMap, Params } from "@angular/router";
import { QueryParamKey } from "@core/routing/route.path";
import { ListAssets$Params, ListBatchGroups$Params } from "@api/functions";

const ISO_DATE_PATTERN = /^\d{4}-\d{2}-\d{2}$/;
// "originalCost,desc" -> "originalCost"
const SORT_SEPARATOR = ',';

// Giá trị boolean trên query string
enum BooleanParam {
    TRUE = 'true',
    FALSE = 'false',
}

// Tab + bộ lọc + trang nằm trên query string - F5 / chia sẻ link giữ nguyên
export interface AssetListQuery extends PageQuery {
    tab: AssetListTab;
    q: string;
    assetTypeId: string | null;
    status: AssetStatus | null;
    managingUnitId: string | null;
    supplierId: string | null;
    // YYYY-MM-DD, chỉ tab tài sản cá biệt
    warrantyFrom: string | null;
    warrantyTo: string | null;
    // Chỉ có nghĩa khi đã chọn loại
    attr: AttributeCriterion[];
    // [TC] - chung cho hai tab; chỉ dựng ô lọc khi có ASSET_FINANCE_VIEW
    financeRecorded: boolean | null;
}

export type AssetListFilter = Pick<AssetListQuery,
    'q' | 'assetTypeId' | 'status' | 'managingUnitId' | 'supplierId' | 'warrantyFrom' | 'warrantyTo' | 'attr' | 'financeRecorded'>;

export type AssetListFilterPatch = Partial<AssetListFilter>;

export const EMPTY_ASSET_FILTER: AssetListFilter = {
    q: '',
    assetTypeId: null,
    status: null,
    managingUnitId: null,
    supplierId: null,
    warrantyFrom: null,
    warrantyTo: null,
    attr: [],
    financeRecorded: null,
};

function readEnum<T extends string>(values: readonly T[], value: string | null): T | null {
    return values.includes(value as T) ? value as T : null;
}

function readDate(value: string | null): string | null {
    return value && ISO_DATE_PATTERN.test(value) ? value : null;
}

function readBoolean(value: string | null): boolean | null {
    switch (value) {
        case BooleanParam.TRUE:
            return true;
        case BooleanParam.FALSE:
            return false;
        default:
            return null;
    }
}

export function readAssetListQuery(params: ParamMap): AssetListQuery {
    const tab = readEnum(Object.values(AssetListTab), params.get(QueryParamKey.TAB)) ?? AssetListTab.ASSETS;
    const assetTab = tab === AssetListTab.ASSETS;
    const assetTypeId = params.get(QueryParamKey.ASSET_TYPE_ID);
    return {
        tab,
        q: params.get(QueryParamKey.SEARCH) ?? '',
        assetTypeId,
        status: readEnum(Object.values(AssetStatus), params.get(QueryParamKey.STATUS)),
        managingUnitId: params.get(QueryParamKey.MANAGING_UNIT_ID),
        supplierId: params.get(QueryParamKey.SUPPLIER_ID),
        warrantyFrom: assetTab ? readDate(params.get(QueryParamKey.WARRANTY_FROM)) : null,
        warrantyTo: assetTab ? readDate(params.get(QueryParamKey.WARRANTY_TO)) : null,
        attr: assetTypeId ? readAttrParams(params.getAll(QueryParamKey.ATTR)) : [],
        financeRecorded: readBoolean(params.get(QueryParamKey.FINANCE_RECORDED)),
        page: readPageIndex(params.get(QueryParamKey.PAGE)),
        size: readPageSize(params.get(QueryParamKey.SIZE)),
        sort: params.get(QueryParamKey.SORT),
    };
}

// Bỏ giá trị mặc định cho URL gọn; null = xóa khỏi query string; mảng attr -> tham số lặp
export function toAssetListParams(query: AssetListQuery): Params {
    return {
        [QueryParamKey.TAB]: query.tab !== AssetListTab.ASSETS ? query.tab : null,
        [QueryParamKey.SEARCH]: query.q.trim() || null,
        [QueryParamKey.ASSET_TYPE_ID]: query.assetTypeId,
        [QueryParamKey.STATUS]: query.status,
        [QueryParamKey.MANAGING_UNIT_ID]: query.managingUnitId,
        [QueryParamKey.SUPPLIER_ID]: query.supplierId,
        [QueryParamKey.WARRANTY_FROM]: query.warrantyFrom,
        [QueryParamKey.WARRANTY_TO]: query.warrantyTo,
        [QueryParamKey.ATTR]: query.assetTypeId && query.attr.length > 0 ? toAttrParams(query.attr) : null,
        [QueryParamKey.FINANCE_RECORDED]: query.financeRecorded === null
            ? null
            : (query.financeRecorded ? BooleanParam.TRUE : BooleanParam.FALSE),
        [QueryParamKey.PAGE]: query.page > 0 ? query.page : null,
        [QueryParamKey.SIZE]: query.size !== DEFAULT_PAGE_SIZE ? query.size : null,
        [QueryParamKey.SORT]: query.sort,
    };
}

// Phần chung của hai endpoint danh sách
function commonListParams(query: AssetListQuery) {
    return {
        q: query.q.trim() || undefined,
        assetTypeId: query.assetTypeId ?? undefined,
        status: query.status ?? undefined,
        managingUnitId: query.managingUnitId ?? undefined,
        supplierId: query.supplierId ?? undefined,
        attr: query.assetTypeId && query.attr.length > 0 ? toAttrParams(query.attr) : undefined,
        financeRecorded: query.financeRecorded ?? undefined,
        page: query.page,
        size: query.size,
        sort: query.sort ? [query.sort] : undefined,
    };
}

export function toListAssetsParams(query: AssetListQuery): ListAssets$Params {
    return {
        ...commonListParams(query),
        warrantyFrom: query.warrantyFrom ?? undefined,
        warrantyTo: query.warrantyTo ?? undefined,
    };
}

export function toListBatchGroupsParams(query: AssetListQuery): ListBatchGroups$Params {
    return commonListParams(query);
}

export function hasActiveFilters(filter: AssetListFilter): boolean {
    return filter.q.trim() !== ''
        || filter.assetTypeId !== null
        || filter.status !== null
        || filter.managingUnitId !== null
        || filter.supplierId !== null
        || filter.warrantyFrom !== null
        || filter.warrantyTo !== null
        || filter.attr.length > 0
        || filter.financeRecorded !== null;
}

// Đổi tab: giữ bộ lọc chung (kể cả financeRecorded); bỏ loại, thuộc tính, hạn bảo hành, sắp xếp; về trang 0
export function switchTab(query: AssetListQuery, tab: AssetListTab): AssetListQuery {
    return {
        ...query,
        tab,
        assetTypeId: null,
        attr: [],
        warrantyFrom: null,
        warrantyTo: null,
        sort: null,
        page: 0,
    };
}

// sort=originalCost,(asc|desc)
export function isFinanceSort(sort: string | null): boolean {
    return !!sort && sort.split(SORT_SEPARATOR)[0] === AssetColumn.FINANCE;
}

// Không có ASSET_FINANCE_VIEW: bỏ lọc / sắp [TC] từ link cũ thay vì để server trả 403
export function withoutFinance(query: AssetListQuery): AssetListQuery {
    return { ...query, financeRecorded: null, sort: isFinanceSort(query.sort) ? null : query.sort };
}