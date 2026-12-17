import { DatePipe } from "@angular/common";
import { ChangeDetectionStrategy, Component, computed, inject, signal } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatDialog } from "@angular/material/dialog";
import { MatIcon } from "@angular/material/icon";
import { MatProgressBar } from "@angular/material/progress-bar";
import { MatTab, MatTabGroup } from "@angular/material/tabs";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { AttributeDefinitionResponse, BatchAction, BatchDetailResponse, CatalogStatus } from "@api/models";
import { ASSET_STATUS_LABELS, BATCH_ACTION_LABELS, CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AppUrl, RouteParamKey, RoutePath } from "@core/routing/route.path";
import { AssetKindLabel, AssetMessage, deleteConfirmMessage } from "../../assets-messages";
import { AssetReferenceStore } from "../../data/asset-reference.store";
import { ASSET_STATUS_TONES, AssetFieldLabel, BATCH_ACTION_ICONS, BATCH_HEADER_ACTIONS, COUNTER_STATUSES, counterOf, DATE_TIME_FORMAT, QuantityTile } from "../../data/asset-ui";
import { BatchDetailStore } from "../../data/batch-detail.store";
import { AttributeValueList } from "@shared/forms/attribute-value-list/attribute-value-list";
import { ActionOutcome, confirmAndRun, needsReload } from "@shared/ui/confirm-dialog/confirm-and-run";
import { ConfirmTone } from "@shared/ui/confirm-dialog/confirm-dialog.model";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { ToastService } from "@shared/ui/toast/toast.service";
import { catchError, distinctUntilChanged, EMPTY, map, of, switchMap } from "rxjs";

// Chi tiết lô: khối số lượng theo trạng thái (tổng = số lượng nhập), link lô gốc khi được tách
@Component({
    selector: 'app-batch-detail-page',
    imports: [RouterLink, DatePipe, MatButton, MatIconButton, MatIcon, MatProgressBar, MatTabGroup, MatTab, StatusChip, AttributeValueList],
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
        }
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