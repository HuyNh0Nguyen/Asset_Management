import { BreakpointObserver } from "@angular/cdk/layout";
import { DatePipe } from "@angular/common";
import { ChangeDetectionStrategy, Component, computed, inject, input, output, signal } from "@angular/core";
import { toSignal } from "@angular/core/rxjs-interop";
import { MatIcon } from "@angular/material/icon";
import { MatSort, MatSortHeader, Sort } from "@angular/material/sort";
import { MatTableModule } from "@angular/material/table";
import { Router } from "@angular/router";
import { AssetStatus, BatchGroupResponse, BatchListItemResponse, CatalogStatus } from "@api/models";
import { ASSET_STATUS_LABELS, CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AppUrl, RoutePath } from "@core/routing/route.path";
import { AssetMessage } from "../../assets-messages";
import { AssetBreakpoint, BatchGroupColumn, COUNTER_STATUSES, counterOf, DATE_FORMAT, DESKTOP_GROUP_COLUMNS, PHONE_GROUP_COLUMNS, TABLET_GROUP_COLUMNS } from "../../data/asset-ui";
import { map } from "rxjs";
import { FinanceCell } from "../finance-cell/finance-cell";
import { FinanceCellPart, FinanceFieldLabel, FinanceKind } from "../../data/finance-ui";
import { FinanceMessage } from "../../finance-messages";

// Khóa nhóm: loại + tên không phân biệt hoa thường (khớp collation _ci)
function groupKey(group: BatchGroupResponse): string {
    return `${group.assetType.id}:${group.name.toLocaleLowerCase()}`;
}

// Bảng tab Tồn kho theo lô: dòng nhóm mở rộng ra các lô đã có sẵn trong phản hồi - không gọi thêm API.
// Dòng nhóm không có cột tiền; chỉ bảng lô mở rộng có Đơn giá / Còn lại theo từng lô
@Component({
    selector: 'app-batch-group-table',
    imports: [MatTableModule, MatSort, MatSortHeader, MatIcon, DatePipe, FinanceCell],
    templateUrl: './batch-group-table.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BatchGroupTable {

    private readonly router = inject(Router);
    private readonly breakpoints = inject(BreakpointObserver);

    readonly groups = input.required<readonly BatchGroupResponse[]>();
    readonly sort = input.required<Sort>();
    readonly showFinance = input(false);
    readonly sortChange = output<Sort>();

    private readonly expandedKeys = signal<ReadonlySet<string>>(new Set());
    private readonly isPhone = toSignal(
        this.breakpoints.observe(AssetBreakpoint.PHONE).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    protected readonly isCompact = toSignal(
        this.breakpoints.observe(AssetBreakpoint.TABLET).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    protected readonly columns = computed(() => {
        if (this.isPhone()) {
            return PHONE_GROUP_COLUMNS;
        }
        return this.isCompact() ? TABLET_GROUP_COLUMNS : DESKTOP_GROUP_COLUMNS;
    });

    protected readonly Column = BatchGroupColumn;
    protected readonly Status = AssetStatus;
    protected readonly detailColumns = [BatchGroupColumn.DETAIL];
    protected readonly counterStatuses = COUNTER_STATUSES;
    protected readonly counterOf = counterOf;
    protected readonly statusLabels = ASSET_STATUS_LABELS;
    protected readonly dateFormat = DATE_FORMAT;
    protected readonly emptyValue = AssetMessage.EMPTY_VALUE;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly inactiveLabel = CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE];
    protected readonly financeKind = FinanceKind.BATCH;
    protected readonly financePart = FinanceCellPart;
    protected readonly unitCostLabel = FinanceFieldLabel.UNIT_COST;
    protected readonly residualLabel = FinanceMessage.RESIDUAL_COLUMN;
    protected readonly trackGroup = (_: number, group: BatchGroupResponse): string => groupKey(group);

    protected isExpanded(group: BatchGroupResponse): boolean {
        return this.expandedKeys().has(groupKey(group));
    }

    protected toggle(group: BatchGroupResponse): void {
        const key = groupKey(group);
        this.expandedKeys.update((keys) => {
            const next = new Set(keys);
            if (!next.delete(key)) {
                next.add(key);
            }
            return next;
        });
    }

    protected openBatch(batch: BatchListItemResponse): void {
        void this.router.navigate([AppUrl.ASSETS, RoutePath.BATCHES, batch.id]);
    }
}