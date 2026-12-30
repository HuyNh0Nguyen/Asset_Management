import { DatePipe } from "@angular/common";
import { ChangeDetectionStrategy, Component, computed, inject, signal } from "@angular/core";
import { takeUntilDestroyed, toSignal } from "@angular/core/rxjs-interop";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatDialog } from "@angular/material/dialog";
import { MatIcon } from "@angular/material/icon";
import { MatProgressBar } from "@angular/material/progress-bar";
import { MatTab, MatTabGroup } from "@angular/material/tabs";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { AttributeDefinitionResponse, BatchAction, BatchDetailResponse, CatalogStatus } from "@api/models";
import { ASSET_STATUS_LABELS, BATCH_ACTION_LABELS, CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AppUrl, QueryParamKey, RouteParamKey, RoutePath } from "@core/routing/route.path";
import { AssetKindLabel, AssetMessage, deleteConfirmMessage } from "../../assets-messages";
import { AssetReferenceStore } from "../../data/asset-reference.store";
import { ASSET_STATUS_TONES, AssetDetailTab, AssetFieldLabel, BATCH_ACTION_ICONS, BATCH_HEADER_ACTIONS, COUNTER_STATUSES, counterOf, DATE_TIME_FORMAT, FINANCE_TAB_INDEX, QuantityTile } from "../../data/asset-ui";
import { BatchDetailStore } from "../../data/batch-detail.store";
import { AttributeValueList } from "@shared/forms/attribute-value-list/attribute-value-list";
import { ActionOutcome, confirmAndRun, needsReload } from "@shared/ui/confirm-dialog/confirm-and-run";
import { ConfirmTone } from "@shared/ui/confirm-dialog/confirm-dialog.model";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { ToastService } from "@shared/ui/toast/toast.service";
import { catchError, distinctUntilChanged, EMPTY, map, of, switchMap } from "rxjs";
import { FinancePanel } from "../../components/finance-panel/finance-panel";
import { dateOnly, defaultMonthsOf, FinanceKind, toBatchFinanceRequest } from "../../data/finance-ui";
import { FinanceSaveFn } from "../../components/finance-form-dialog/finance-form-dialog.model";
import { FinanceMessage } from "../../finance-messages";

// Chi tiết lô: khối số lượng theo trạng thái (tổng = số lượng nhập), link lô gốc khi được tách.
// Tab Tài chính theo đơn vị quản lý của chính lô này
@Component({
    selector: 'app-batch-detail-page',
    imports: [RouterLink, DatePipe, MatButton, MatIconButton, MatIcon, MatProgressBar, MatTabGroup, MatTab, StatusChip, AttributeValueList, FinancePanel],
    templateUrl: './batch-detail-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [BatchDetailStore],
})
export class BatchDetailPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly store = inject(BatchDetailStore);
    private readonly reference = inject(AssetReferenceStore);
    private readonly dialog = inject(MatDialog);
    private readonly toast = inject(ToastService);

    private readonly requestedTab = toSignal(
        this.route.queryParamMap.pipe(map((params) => params.get(QueryParamKey.TAB))),
        { initialValue: null },
    );
    
    protected readonly batch = this.store.batch;
    protected readonly loading = this.store.loading;
    protected readonly definitions = signal<AttributeDefinitionResponse[]>([]);
    protected readonly headerActions = computed(() => {
        const batch = this.batch();
        return batch ? BATCH_HEADER_ACTIONS.filter((action) => batch.allowedActions.includes(action)) : [];
    });
    protected readonly supplierInactive = computed(() => this.batch()?.supplier.status === CatalogStatus.INACTIVE);
    protected readonly quantityTiles = computed<QuantityTile[]>(() => {
        const batch = this.batch();
        if (!batch) {
            return [];
        }
        return [
            { label: AssetFieldLabel.QUANTITY, value: batch.quantity, toneClass: '' },
            ...COUNTER_STATUSES.map((status) => ({
                label: ASSET_STATUS_LABELS[status],
                value: counterOf(batch, status),
                toneClass: `quantity-tile-${ASSET_STATUS_TONES[status]}`,
            })),
        ];
    });

    // ---------- Tài chính ----------
    protected readonly canEditFinance = computed(() =>
        this.batch()?.allowedActions.includes(BatchAction.EDIT_FINANCE) ?? false);
    // Ngày bắt đầu mặc định của lô = ngày nhập lô; số tháng = mặc định của loại
    protected readonly suggestedStartDate = computed(() => dateOnly(this.batch()?.createdAt));
    protected readonly suggestedMonths = computed(() =>
        defaultMonthsOf(this.reference.assetTypes(), this.batch()?.assetType.id));
    protected readonly selectedTabIndex = computed(() =>
        this.requestedTab() === AssetDetailTab.FINANCE && this.batch()?.finance ? FINANCE_TAB_INDEX : 0);
    protected readonly saveFinance: FinanceSaveFn = (id, value) =>
        this.store.updateFinance(id, toBatchFinanceRequest(value));
    protected readonly financeKind = FinanceKind.BATCH;
    protected readonly financeText = FinanceMessage;

    protected readonly listUrl = AppUrl.BATCHES;
    protected readonly label = AssetFieldLabel;
    protected readonly message = AssetMessage;
    protected readonly actionLabels = BATCH_ACTION_LABELS;
    protected readonly actionIcons = BATCH_ACTION_ICONS;
    protected readonly deleteAction = BatchAction.DELETE;
    protected readonly dateTimeFormat = DATE_TIME_FORMAT;
    protected readonly emptyValue = AssetMessage.EMPTY_VALUE;
    protected readonly inactiveLabel = CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE];
    protected readonly mutedTone = StatusTone.MUTED;

    constructor() {
        this.reference.ensureLoaded();
        // Link "Tách từ lô" điều hướng sang lô khác cùng route - phải theo dõi :id
        this.route.paramMap
            .pipe(
                map((params) => params.get(RouteParamKey.ID) ?? ''),
                distinctUntilChanged(),
                switchMap((id) => this.store.load(id).pipe(catchError(() => {
                    void this.router.navigateByUrl(AppUrl.BATCHES);
                    return EMPTY;
                }))),
                switchMap((batch) => this.reference.definitionsOf(batch.assetType.id).pipe(catchError(() => of([])))),
                takeUntilDestroyed(),
            )
            .subscribe((definitions) => this.definitions.set(definitions));
    }

    protected splitSourceLink(batch: BatchDetailResponse): string[] {
        return batch.splitFromBatch ? [AppUrl.BATCHES, batch.splitFromBatch.id] : [];
    }

    protected runAction(action: BatchAction): void {
        const batch = this.batch();
        if (!batch) {
            return;
        }
        switch (action) {
            case BatchAction.EDIT:
                void this.router.navigate([AppUrl.BATCHES, batch.id, RoutePath.EDIT]);
                return;
            case BatchAction.DELETE:
                this.confirmDelete(batch);
                return;
            // Đổi số lượng nằm trong trang sửa; tài chính nằm trong tab Tài chính
            case BatchAction.CHANGE_QUANTITY:
            case BatchAction.EDIT_FINANCE:
                return;
        }
    }

    protected reloadBatch(): void {
        this.store.reload();
    }

    protected backToList(): void {
        void this.router.navigateByUrl(AppUrl.BATCHES);
    }

    private confirmDelete(batch: BatchDetailResponse): void {
        confirmAndRun(this.dialog, this.toast, {
            title: AssetMessage.BATCH_DELETE_TITLE,
            message: deleteConfirmMessage(AssetKindLabel.BATCH, batch.code, batch.name),
            confirmLabel: BATCH_ACTION_LABELS[BatchAction.DELETE],
            tone: ConfirmTone.DANGER,
        }, () => this.store.delete(batch.id), AssetMessage.BATCH_DELETED).subscribe((outcome) => {
            if (outcome === ActionOutcome.DONE) {
                void this.router.navigateByUrl(AppUrl.BATCHES);
            } else if (needsReload(outcome)) {
                this.store.reload();
            }
        });
    }
}