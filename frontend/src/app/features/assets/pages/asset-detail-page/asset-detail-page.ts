import { DatePipe } from "@angular/common";
import { ChangeDetectionStrategy, Component, computed, inject, signal } from "@angular/core";
import { takeUntilDestroyed, toSignal } from "@angular/core/rxjs-interop";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatDialog } from "@angular/material/dialog";
import { MatIcon } from "@angular/material/icon";
import { MatProgressBar } from "@angular/material/progress-bar";
import { MatTab, MatTabGroup } from "@angular/material/tabs";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { AssetAction, AssetDetailResponse, AssetStatus, AttributeDefinitionResponse, CatalogStatus } from "@api/models";
import { ASSET_ACTION_LABELS, ASSET_STATUS_LABELS, CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AppUrl, QueryParamKey, RouteParamKey, RoutePath } from "@core/routing/route.path";
import { AssetKindLabel, AssetMessage, deleteConfirmMessage } from "../../assets-messages";
import { AssetDetailStore } from "../../data/asset-detail.store";
import { AssetReferenceStore } from "../../data/asset-reference.store";
import { ASSET_ACTION_ICONS, ASSET_HEADER_ACTIONS, ASSET_STATUS_TONES, AssetDetailTab, AssetFieldLabel, DATE_FORMAT, DATE_TIME_FORMAT, FINANCE_TAB_INDEX, isPastDate } from "../../data/asset-ui";
import { AttributeValueList } from "@shared/forms/attribute-value-list/attribute-value-list";
import { ActionOutcome, confirmAndRun, needsReload } from "@shared/ui/confirm-dialog/confirm-and-run";
import { ConfirmTone } from "@shared/ui/confirm-dialog/confirm-dialog.model";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { ToastService } from "@shared/ui/toast/toast.service";
import { catchError, distinctUntilChanged, EMPTY, map, of, switchMap } from "rxjs";
import { defaultMonthsOf, FinanceKind, toAssetFinanceRequest } from "../../data/finance-ui";
import { FinanceMessage } from "../../finance-messages";
import { FinancePanel } from "../../components/finance-panel/finance-panel";
import { FinanceSaveFn } from "../../components/finance-form-dialog/finance-form-dialog.model";

// Chi tiết tài sản: nút đầu trang dựng chỉ từ allowedActions. Ngoài phạm vi -> 404 như không tồn tại.
// Tab Tài chính chỉ tồn tại khi response có khóa finance
@Component({
    selector: 'app-asset-detail-page',
    imports: [RouterLink, DatePipe, MatButton, MatIconButton, MatIcon, MatProgressBar, MatTabGroup, MatTab, StatusChip, AttributeValueList, FinancePanel],
    templateUrl: './asset-detail-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [AssetDetailStore],
})
export class AssetDetailPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly store = inject(AssetDetailStore);
    private readonly reference = inject(AssetReferenceStore);
    private readonly dialog = inject(MatDialog);
    private readonly toast = inject(ToastService);

    // ?tab=finance - widget phase 9 trỏ thẳng tới tab Tài chính
    private readonly requestedTab = toSignal(
        this.route.queryParamMap.pipe(map((params) => params.get(QueryParamKey.TAB))),
        { initialValue: null },
    );

    protected readonly asset = this.store.asset;
    protected readonly loading = this.store.loading;
    // Gồm cả INACTIVE - giá trị cũ vẫn hiện kèm nhãn "ngừng dùng"
    protected readonly definitions = signal<AttributeDefinitionResponse[]>([]);
    protected readonly headerActions = computed(() => {
        const asset = this.asset();
        return asset ? ASSET_HEADER_ACTIONS.filter((action) => asset.allowedActions.includes(action)) : [];
    });
    protected readonly supplierInactive = computed(() => this.asset()?.supplier.status === CatalogStatus.INACTIVE);

    // ---------- Tài chính ----------
    protected readonly canEditFinance = computed(() =>
        this.asset()?.allowedActions.includes(AssetAction.EDIT_FINANCE) ?? false);
    protected readonly isDisposed = computed(() => this.asset()?.status === AssetStatus.DISPOSED);
    // Gợi ý số tháng = mặc định của loại
    protected readonly suggestedMonths = computed(() =>
        defaultMonthsOf(this.reference.assetTypes(), this.asset()?.assetType.id));
    // Không có finance -> về tab đầu
    protected readonly selectedTabIndex = computed(() =>
        this.requestedTab() === AssetDetailTab.FINANCE && this.asset()?.finance ? FINANCE_TAB_INDEX : 0);
    protected readonly saveFinance: FinanceSaveFn = (id, value) =>
        this.store.updateFinance(id, toAssetFinanceRequest(value));
    protected readonly financeKind = FinanceKind.ASSET;
    protected readonly financeText = FinanceMessage;

    protected readonly listUrl = AppUrl.ASSETS;
    protected readonly label = AssetFieldLabel;
    protected readonly message = AssetMessage;
    protected readonly actionLabels = ASSET_ACTION_LABELS;
    protected readonly actionIcons = ASSET_ACTION_ICONS;
    protected readonly deleteAction = AssetAction.DELETE;
    protected readonly dateFormat = DATE_FORMAT;
    protected readonly dateTimeFormat = DATE_TIME_FORMAT;
    protected readonly emptyValue = AssetMessage.EMPTY_VALUE;
    protected readonly inactiveLabel = CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE];
    protected readonly mutedTone = StatusTone.MUTED;
    protected readonly isPastDate = isPastDate;

    constructor() {
        this.reference.ensureLoaded();
        // Theo :id - điều hướng giữa hai bản ghi dùng lại component; 404 đã được interceptor toast
        this.route.paramMap
            .pipe(
                map((params) => params.get(RouteParamKey.ID) ?? ''),
                distinctUntilChanged(),
                switchMap((id) => this.store.load(id).pipe(catchError(() => {
                    void this.router.navigateByUrl(AppUrl.ASSETS);
                    return EMPTY;
                }))),
                switchMap((asset) => this.reference.definitionsOf(asset.assetType.id).pipe(catchError(() => of([])))),
                takeUntilDestroyed(),
            )
            .subscribe((definitions) => this.definitions.set(definitions));
    }

    protected statusLabel(status: AssetStatus): string {
        return ASSET_STATUS_LABELS[status];
    }

    protected statusTone(status: AssetStatus): StatusTone {
        return ASSET_STATUS_TONES[status];
    }

    protected runAction(action: AssetAction): void {
        const asset = this.asset();
        if (!asset) {
            return;
        }
        switch (action) {
            case AssetAction.EDIT:
                void this.router.navigate([AppUrl.ASSETS, asset.id, RoutePath.EDIT]);
                return;
            case AssetAction.DELETE:
                this.confirmDelete(asset);
                return;
            // Nút nằm trong tab Tài chính, không lên thanh đầu trang
            case AssetAction.EDIT_FINANCE:
                return;
        }
    }

    // Form tài chính đóng vì quyền / trạng thái vừa đổi (403 / 422 / 409): nạp lại để tab và nút theo dữ liệu mới
    protected reloadAsset(): void {
        this.store.reload();
    }

    // 404 khi lưu tài chính: tài sản vừa bị xóa nhập nhầm
    protected backToList(): void {
        void this.router.navigateByUrl(AppUrl.ASSETS);
    }

    private confirmDelete(asset: AssetDetailResponse): void {
        confirmAndRun(this.dialog, this.toast, {
            title: AssetMessage.ASSET_DELETE_TITLE,
            message: deleteConfirmMessage(AssetKindLabel.ASSET, asset.code, asset.name),
            confirmLabel: ASSET_ACTION_LABELS[AssetAction.DELETE],
            tone: ConfirmTone.DANGER,
        }, () => this.store.delete(asset.id), AssetMessage.ASSET_DELETED).subscribe((outcome) => {
            if (outcome === ActionOutcome.DONE) {
                void this.router.navigateByUrl(AppUrl.ASSETS);
            } else if (needsReload(outcome)) {
                // 422 ASSET_DELETION_BLOCKED (lưới RESTRICT): nạp lại để nút Xóa biến mất
                this.store.reload();
            }
        });
    }
}