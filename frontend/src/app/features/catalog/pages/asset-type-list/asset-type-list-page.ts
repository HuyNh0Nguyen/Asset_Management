import { BreakpointObserver } from "@angular/cdk/layout";
import { ChangeDetectionStrategy, Component, computed, inject, ViewContainerRef } from "@angular/core";
import { toSignal } from "@angular/core/rxjs-interop";
import { FormControl, ReactiveFormsModule } from "@angular/forms";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatFormField, MatPrefix } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { MatMenu, MatMenuItem, MatMenuTrigger } from "@angular/material/menu";
import { MatProgressBar } from "@angular/material/progress-bar";
import { MatSlideToggle } from "@angular/material/slide-toggle";
import { MatTableModule } from "@angular/material/table";
import { Router } from "@angular/router";
import { AssetTypeAction, AssetTypeResponse, CatalogStatus, Permission } from "@api/models";
import { ASSET_TYPE_ACTION_LABELS } from "@core/i18n/labels.vi";
import { AppUrl } from "@core/routing/route.path";
import { CatalogMessage, usageSummary } from "../../catalog-messages";
import { AssetTypeActions } from "../../data/asset-type-actions";
import { AssetTypesStore } from "../../data/asset-types.store";
import { ASSET_TYPE_ACTION_ICONS, ASSET_TYPE_MENU_ACTIONS, AssetTypeColumn, assetTypeColumnsWithPrice, CatalogBreakpoint, catalogStatusLabel, catalogStatusTone, DESKTOP_ASSET_TYPE_COLUMNS, PHONE_ASSET_TYPE_COLUMNS, trackingModeLabel } from "../../data/catalog-ui";
import { normalizeSearchText } from "@shared/text/normalize-search-text";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { map } from "rxjs";
import { ActionOutcome, needsReload } from "@shared/ui/confirm-dialog/confirm-and-run";
import { MoneyPipe } from "@shared/text/money.pipe";
import { SessionStore } from "@core/auth/session.store";
import { CatalogFinanceMessage } from "../../catalog-finance-messages";
import { StatusTone } from "@shared/ui/status-chip/status-tone";

// Trọn danh sách (không phân trang), lọc phía client; bấm dòng -> trang chi tiết.
// Mở cho CATALOG_MANAGE hoặc ASSET_FINANCE_VIEW - nút và menu theo quyền / allowedActions
@Component({
    selector: 'app-asset-type-list-page',
    imports: [
        ReactiveFormsModule,
        MatTableModule,
        MatFormField,
        MatPrefix,
        MatInput,
        MatIcon,
        MatButton,
        MatIconButton,
        MatMenu,
        MatMenuItem,
        MatMenuTrigger,
        MatSlideToggle,
        MatProgressBar,
        StatusChip,
        MoneyPipe,
    ],
    templateUrl: './asset-type-list-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AssetTypeListPage {

    private readonly store = inject(AssetTypesStore);
    private readonly actions = inject(AssetTypeActions);
    private readonly router = inject(Router);
    private readonly session = inject(SessionStore);
    private readonly viewContainerRef = inject(ViewContainerRef);

    protected readonly isPhone = toSignal(
        inject(BreakpointObserver).observe(CatalogBreakpoint.PHONE).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    protected readonly Column = AssetTypeColumn;
    protected readonly loading = this.store.loading;
    protected readonly searchControl = new FormControl('', { nonNullable: true });
    protected readonly hideInactiveControl = new FormControl(false, { nonNullable: true });
    private readonly search = toSignal(this.searchControl.valueChanges, { initialValue: '' });
    private readonly hideInactive = toSignal(this.hideInactiveControl.valueChanges, { initialValue: false });

    // Nút "Thêm loại": route đã mở cho Kế toán nên phải chặn theo quyền (backend vẫn 403)
    protected readonly canManage = computed(() => this.session.hasPermission(Permission.CATALOG_MANAGE));
    // ANY_SCOPE: hoặc mọi dòng có finance, hoặc không dòng nào
    protected readonly showPrice = computed(() => this.store.types().some((type) => !!type.finance));
    protected readonly columns = computed(() => (this.isPhone() 
        ? PHONE_ASSET_TYPE_COLUMNS 
        : assetTypeColumnsWithPrice(DESKTOP_ASSET_TYPE_COLUMNS, this.showPrice())));
    protected readonly rows = computed(() => {
        const keyword = normalizeSearchText(this.search());
        return this.store.types().filter((type) =>
            (!this.hideInactive() || type.status === CatalogStatus.ACTIVE)
            && (!keyword || normalizeSearchText(`${type.code} ${type.name}`).includes(keyword)));
    });
    protected readonly emptyText = computed(() =>
        this.store.types().length === 0 ? CatalogMessage.ASSET_TYPE_EMPTY : CatalogMessage.ASSET_TYPE_NO_MATCH);

    protected readonly trackingModeLabel = trackingModeLabel;
    protected readonly statusLabel = catalogStatusLabel;
    protected readonly statusTone = catalogStatusTone;
    protected readonly actionLabels = ASSET_TYPE_ACTION_LABELS;
    protected readonly actionIcons = ASSET_TYPE_ACTION_ICONS;
    protected readonly deleteAction = AssetTypeAction.DELETE;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly usageSummary = usageSummary;
    protected readonly financeText = CatalogFinanceMessage;
    protected readonly warningTone = StatusTone.WARNING;

    constructor() {
        this.store.load();
    }

    // Menu dựng chỉ từ allowedActions
    protected menuActions(type: AssetTypeResponse): AssetTypeAction[] {
        return ASSET_TYPE_MENU_ACTIONS.filter((action) => type.allowedActions.includes(action));
    }

    protected openDetail(type: AssetTypeResponse): void {
        void this.router.navigate([AppUrl.ASSET_TYPES, type.id]);
    }

    // Thêm xong chuyển sang trang chi tiết để khai thuộc tính
    protected create(): void {
        this.actions.openForm(undefined, this.viewContainerRef).subscribe((result) => {
            if (result) {
                this.openDetail(result);
            } else if (result == null) {
                this.store.load();
            }
        });
    }

    protected run(action: AssetTypeAction, type: AssetTypeResponse): void {
        switch (action) {
            case AssetTypeAction.EDIT:
            case AssetTypeAction.CHANGE_TRACKING_MODE:
                this.actions.openForm(type, this.viewContainerRef).subscribe((result) => {
                    if (result !== undefined) {
                        this.store.load();
                    }
                });
                return;
            case AssetTypeAction.DEACTIVATE:
                this.actions.deactivate(type).subscribe((outcome) => this.reloadIfNeeded(outcome));
                return;
            case AssetTypeAction.REACTIVATE:
                this.actions.reactivate(type).subscribe((outcome) => this.reloadIfNeeded(outcome));
                return;
            case AssetTypeAction.DELETE:
                this.actions.delete(type).subscribe((outcome) => this.reloadIfNeeded(outcome));
                return;
            case AssetTypeAction.EDIT_FINANCE:
                this.openDetail(type);
                return;
        }
    }

    private reloadIfNeeded(outcome: ActionOutcome): void {
        if (needsReload(outcome)) {
            this.store.load();
        }
    }
}