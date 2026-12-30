import { BreakpointObserver } from "@angular/cdk/layout";
import { DatePipe } from "@angular/common";
import { ChangeDetectionStrategy, Component, computed, inject, input, output } from "@angular/core";
import { toSignal } from "@angular/core/rxjs-interop";
import { MatSort, MatSortHeader, Sort } from "@angular/material/sort";
import { MatTableModule } from "@angular/material/table";
import { Router } from "@angular/router";
import { AssetListItemResponse, AssetStatus, CatalogStatus } from "@api/models";
import { ASSET_STATUS_LABELS, CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AppUrl } from "@core/routing/route.path";
import { AssetMessage } from "../../assets-messages";
import { ASSET_STATUS_TONES, AssetBreakpoint, AssetColumn, assetColumnsWithFinance, DATE_FORMAT, DESKTOP_ASSET_COLUMNS, isPastDate, PHONE_ASSET_COLUMNS, TABLET_ASSET_COLUMNS } from "../../data/asset-ui";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { map } from "rxjs";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { FinanceCell } from "../finance-cell/finance-cell";
import { FinanceFieldLabel, FinanceKind } from "../../data/finance-ui";

// Bảng tab Tài sản cá biệt - sắp xếp phía server, bấm dòng mở chi tiết
@Component({
    selector: 'app-asset-table',
    imports: [MatTableModule, MatSort, MatSortHeader, DatePipe, StatusChip, FinanceCell],
    templateUrl: './asset-table.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AssetTable {

    private readonly router = inject(Router);
    private readonly breakpoints = inject(BreakpointObserver);

    readonly assets = input.required<readonly AssetListItemResponse[]>();
    readonly sort = input.required<Sort>();
    // Có ASSET_FINANCE_VIEW ở bất kỳ phạm vi - dựng cột; từng ô vẫn theo finance của dòng
    readonly showFinance = input(false);
    readonly sortChange = output<Sort>();

    protected readonly isPhone = toSignal(
        this.breakpoints.observe(AssetBreakpoint.PHONE).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    // Gồm cả điện thoại (max-width)
    protected readonly isCompact = toSignal(
        this.breakpoints.observe(AssetBreakpoint.TABLET).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    // Điện thoại không có cột Tài chính
    protected readonly columns = computed(() => {
        if (this.isPhone()) {
            return PHONE_ASSET_COLUMNS;
        }
        return assetColumnsWithFinance(this.isCompact() ? TABLET_ASSET_COLUMNS : DESKTOP_ASSET_COLUMNS,
            this.showFinance());
    });

    protected readonly Column = AssetColumn;
    protected readonly financeKind = FinanceKind.ASSET;
    protected readonly financeLabel = FinanceFieldLabel.ORIGINAL_COST;
    protected readonly dateFormat = DATE_FORMAT;
    protected readonly emptyValue = AssetMessage.EMPTY_VALUE;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly inactiveLabel = CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE];
    protected readonly isPastDate = isPastDate;
    protected readonly trackById = (_: number, asset: AssetListItemResponse): string => asset.id;

    protected statusLabel(status: AssetStatus): string {
        return ASSET_STATUS_LABELS[status];
    }

    protected statusTone(status: AssetStatus): StatusTone {
        return ASSET_STATUS_TONES[status];
    }

    protected open(asset: AssetListItemResponse): void {
        void this.router.navigate([AppUrl.ASSETS, asset.id]);
    }
}