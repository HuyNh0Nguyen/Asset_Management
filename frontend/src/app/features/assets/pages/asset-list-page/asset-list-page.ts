import { ChangeDetectionStrategy, Component, computed, effect, inject, untracked } from "@angular/core";
import { toObservable, toSignal } from "@angular/core/rxjs-interop";
import { MatButton } from "@angular/material/button";
import { MatIcon } from "@angular/material/icon";
import { PageEvent } from "@angular/material/paginator";
import { Sort } from "@angular/material/sort";
import { MatTabLink, MatTabNav, MatTabNavPanel } from "@angular/material/tabs";
import { ActivatedRoute, Params, Router, RouterLink } from "@angular/router";
import { AttributeDefinitionResponse, Permission } from "@api/models";
import { SessionStore } from "@core/auth/session.store";
import { AppUrl } from "@core/routing/route.path";
import { AssetMessage, emptyListMessage } from "../../assets-messages";
import { AssetFilterBar } from "../../components/asset-filter-bar/asset-filter-bar";
import { AssetTable } from "../../components/asset-table/asset-table";
import { BatchGroupTable } from "../../components/batch-group-table/batch-group-table";
import { AssetListFilterPatch, AssetListQuery, hasActiveFilters, isFinanceSort, readAssetListQuery, switchTab, toAssetListParams, withoutFinance } from "../../data/asset-list-query";
import { AssetListStore } from "../../data/asset-list.store";
import { AssetReferenceStore } from "../../data/asset-reference.store";
import { ASSET_LIST_TAB_LABELS, AssetListTab } from "../../data/asset-ui";
import { parseSort, toSortParam } from "@shared/table/server-table/page-query.model";
import { ServerTable } from "@shared/table/server-table/server-table";
import { catchError, map, Observable, of, switchMap } from "rxjs";
import { FinanceMessage } from "../../finance-messages";

// Danh sách hai tab. URL là nguồn sự thật: mọi thao tác ghi lên query string, store nạp theo URL
@Component({
    selector: 'app-asset-list-page',
    imports: [RouterLink, MatButton, MatIcon, MatTabNav, MatTabLink, MatTabNavPanel, ServerTable, AssetFilterBar, AssetTable, BatchGroupTable],
    templateUrl: './asset-list-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [AssetListStore],
})
export class AssetListPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly session = inject(SessionStore);
    protected readonly store = inject(AssetListStore);
    protected readonly reference = inject(AssetReferenceStore);

    private readonly urlQuery = toSignal(this.route.queryParamMap.pipe(map(readAssetListQuery)), { requireSync: true });
    // Mức menu (như nút Nhập) - từng ô đọc finance của dòng, FE không tự suy phạm vi
    protected readonly showFinance = computed(() => this.session.hasPermission(Permission.ASSET_FINANCE_VIEW));
    // Link cu mang lọc / sắp [TC] mà không có quyền -> bỏ, không để server trả 403
    protected readonly query = computed(() => this.showFinance() ? this.urlQuery() : withoutFinance(this.urlQuery()));
    protected readonly sort = computed(() => parseSort(this.query().sort));
    protected readonly isAssetTab = computed(() => this.query().tab === AssetListTab.ASSETS);
    protected readonly canCreate = computed(() => this.session.hasPermission(Permission.ASSET_CREATE));
    protected readonly emptyText = computed(() =>
        emptyListMessage(this.query().tab, hasActiveFilters(this.query()), this.canCreate()),
    );
    // totalElements đã thu hẹp về dòng được xem tài chính - nhắc người dùng
    protected readonly financeNarrowed = computed(() =>
        this.query().financeRecorded !== null || isFinanceSort(this.query().sort));

    // Định nghĩa của loại đang lọc - cho attribute-filter (dùng bộ nhớ đệm)
    private readonly filterTypeId = computed(() => this.query().assetTypeId);
    protected readonly definitions = toSignal(
        toObservable(this.filterTypeId).pipe(switchMap((typeId) => this.definitionsOf(typeId))),
        { initialValue: [] },
    );

    protected readonly tabs = Object.values(AssetListTab);
    // Query string của từng tab cho routerLink: tab đang mở giữ nguyên, tab kia giữ bộ lọc chung và về trang 0
    protected readonly tabParams = computed(() => {
        const query = this.query();
        const entries = this.tabs.map((tab) => [
            tab,
            toAssetListParams(tab === query.tab ? query : switchTab(query, tab)),
        ]);
        return Object.fromEntries(entries) as Record<AssetListTab, Params>;
    });
    protected readonly tabLabels = ASSET_LIST_TAB_LABELS;
    protected readonly message = AssetMessage;
    protected readonly narrowedHint = FinanceMessage.NARROWED_HINT;
    protected readonly assetNewUrl = AppUrl.ASSET_NEW;
    protected readonly batchNewUrl = AppUrl.BATCH_NEW;

    constructor() {
        this.reference.ensureLoaded();
        effect(() => {
            const query = this.query();
            untracked(() => this.store.load(query));
        });
    }

    protected applyFilter(patch: AssetListFilterPatch): void {
        this.navigate({ ...this.query(), ...patch, page: 0 });
    }

    protected changePage(event: PageEvent): void {
        this.navigate({ ...this.query(), page: event.pageIndex, size: event.pageSize });
    }

    protected changeSort(sort: Sort): void {
        this.navigate({ ...this.query(), sort: toSortParam(sort), page: 0 });
    }

    private definitionsOf(typeId: string | null): Observable<AttributeDefinitionResponse[]> {
        if (!typeId) {
            return of([]);
        }
        return this.reference.definitionsOf(typeId).pipe(catchError(() => of([])));
    }

    // Thay trọn query string bằng bộ lọc mới
    private navigate(query: AssetListQuery): void {
        void this.router.navigate([], { relativeTo: this.route, queryParams: toAssetListParams(query) });
    }
}