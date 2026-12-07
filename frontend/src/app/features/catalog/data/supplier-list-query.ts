import { ParamMap, Params } from "@angular/router";
import { ListSuppliers$Params } from "@api/functions";
import { CatalogStatus } from "@api/models";
import { QueryParamKey } from "@core/routing/route.path";
import { DEFAULT_PAGE_SIZE, PageQuery, readPageIndex, readPageSize } from "@shared/table/server-table/page-query.model";

// Bộ lọc nằm trên query string - F5 / chia sẻ link giữ nguyên
export interface SupplierListQuery extends PageQuery {
    q: string;
    status: CatalogStatus | null;
}

function readStatus(value: string | null): CatalogStatus | null {
    return (Object.values(CatalogStatus) as string[]).includes(value ?? '') ? value as CatalogStatus : null;
}

export function readSupplierListQuery(params: ParamMap): SupplierListQuery {
    return {
        q: params.get(QueryParamKey.SEARCH) ?? '',
        status: readStatus(params.get(QueryParamKey.STATUS)),
        page: readPageIndex(params.get(QueryParamKey.PAGE)),
        size: readPageSize(params.get(QueryParamKey.SIZE)),
        sort: params.get(QueryParamKey.SORT),
    };
}

// Bỏ giá trị mặc định cho URL gọn; null = xóa khỏi query string
export function toSupplierListParams(query: SupplierListQuery): Params {
    return {
        [QueryParamKey.SEARCH]: query.q.trim() || null,
        [QueryParamKey.STATUS]: query.status,
        [QueryParamKey.PAGE]: query.page > 0 ? query.page : null,
        [QueryParamKey.SIZE]: query.size !== DEFAULT_PAGE_SIZE ? query.size : null,
        [QueryParamKey.SORT]: query.sort,
    };
}

export function toListSuppliersParams(query: SupplierListQuery): ListSuppliers$Params {
    return {
        q: query.q.trim() || undefined,
        status: query.status ?? undefined,
        page: query.page,
        size: query.size,
        sort: query.sort ? [query.sort] : undefined,
    };
}

// Có bộ lọc -> danh sách rỗng nghĩa là "không khớp", không phải "chưa có nhà cung cấp"
export function hasSupplierFilter(query: SupplierListQuery): boolean {
    return query.q.trim() !== '' || query.status !== null;
}