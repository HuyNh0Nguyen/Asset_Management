import { BreakpointObserver } from "@angular/cdk/layout";
import { ChangeDetectionStrategy, Component, computed, inject, ViewContainerRef } from "@angular/core";
import { toSignal } from "@angular/core/rxjs-interop";
import { FormGroup } from "@angular/forms";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatDialog } from "@angular/material/dialog";
import { MatExpansionPanel, MatExpansionPanelHeader, MatExpansionPanelTitle } from "@angular/material/expansion";
import { MatIcon } from "@angular/material/icon";
import { MatMenu, MatMenuItem, MatMenuTrigger } from "@angular/material/menu";
import { MatProgressBar } from "@angular/material/progress-bar";
import { MatTableModule } from "@angular/material/table";
import { MatTooltip } from "@angular/material/tooltip";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { AssetTypeAction, AttributeDefinitionAction, AttributeDefinitionResponse, CatalogStatus } from "@api/models";
import { ASSET_TYPE_ACTION_LABELS, ATTRIBUTE_DEFINITION_ACTION_LABELS, YesNoLabel } from "@core/i18n/labels.vi";
import { AppUrl, RouteParamKey } from "@core/routing/route.path";
import { CatalogMessage, confirmTarget, usageSummary } from "../../catalog-messages";
import { AttributeDefinitionDialogData } from "../../components/attibute-option-editor/attribute-option-form";
import { AttributeDefinitionDialog } from "../../components/attribute-definition-dialog/attribute-definition-dialog";
import { AssetTypeActions } from "../../data/asset-type-actions";
import { AssetTypeDetailStore } from "../../data/asset-type-detail.store";
import { ASSET_TYPE_ACTION_ICONS, ASSET_TYPE_MENU_ACTIONS, ATTRIBUTE_ACTION_ICONS, ATTRIBUTE_MENU_ACTIONS, AttributeColumn, attributeDataTypeLabel, CatalogBreakpoint, catalogStatusLabel, catalogStatusTone, DESKTOP_ATTRIBUTE_COLUMNS, PHONE_ATTRIBUTE_COLUMNS, trackingModeLabel } from "../../data/catalog-ui";
import { sortDefinitions } from "@shared/forms/dynamic-attribute-form/attribute-form.utils";
import { DynamicAttributeForm } from "@shared/forms/dynamic-attribute-form/dynamic-attribute-form";
import { appDialogConfig, DialogWidth } from "@shared/ui/dialog/app-dialog-config";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { ToastService } from "@shared/ui/toast/toast.service";
import { map, Observable } from "rxjs";
import { ActionOutcome, confirmAndRun, needsReload } from "@shared/ui/confirm-dialog/confirm-and-run";
import { MoneyPipe } from "@shared/text/money.pipe";
import { CatalogFinanceMessage } from "../../catalog-finance-messages";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { AssetTypeFinanceDialogData, AssetTypeFinanceResult } from "../../components/asset-type-finance-dialog/asset-type-finance-dialog.model";
import { AssetTypeFinanceDialog } from "../../components/asset-type-finance-dialog/asset-type-finance-dialog";

// Trang riêng theo :id (khuôn role-editor): thông tin loại + thông số tài chính + bảng thuộc tính + xem trước form nhập
@Component({
    selector: 'app-asset-type-detail-page',
    imports: [
        RouterLink,
        MatTableModule,
        MatButton,
        MatIconButton,
        MatIcon,
        MatMenu,
        MatMenuItem,
        MatMenuTrigger,
        MatProgressBar,
        MatTooltip,
        MatExpansionPanel,
        MatExpansionPanelHeader,
        MatExpansionPanelTitle,
        StatusChip,
        DynamicAttributeForm,
        MoneyPipe,
    ],
    templateUrl: './asset-type-detail-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [AssetTypeDetailStore],
})
export class AssetTypeDetailPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly store = inject(AssetTypeDetailStore);
    private readonly typeActions = inject(AssetTypeActions);
    private readonly dialog = inject(MatDialog);
    private readonly toast = inject(ToastService);
    private readonly viewContainerRef = inject(ViewContainerRef);

    private readonly typeId = this.route.snapshot.paramMap.get(RouteParamKey.ID) ?? '';
    protected readonly isPhone = toSignal(
        inject(BreakpointObserver).observe(CatalogBreakpoint.PHONE).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    protected readonly listUrl = AppUrl.ASSET_TYPES;
    protected readonly Column = AttributeColumn;
    protected readonly type = this.store.type;
    protected readonly definitions = this.store.definitions;
    protected readonly loading = this.store.loading;
    protected readonly sortedDefinitions = computed(() => sortDefinitions(this.definitions()));
    protected readonly columns = computed(() => (this.isPhone() ? PHONE_ATTRIBUTE_COLUMNS : DESKTOP_ATTRIBUTE_COLUMNS));
    protected readonly canEdit = computed(() => this.type()?.allowedActions.includes(AssetTypeAction.EDIT) ?? false);
    // Không cần CATALOG_MANAGE - quyết định từ allowedActions của server
    protected readonly canEditFinance = computed(() =>
        this.type()?.allowedActions.includes(AssetTypeAction.EDIT_FINANCE) ?? false);
    protected readonly headerActions = computed(() => {
        const type = this.type();
        return type ? ASSET_TYPE_MENU_ACTIONS.filter((action) => type.allowedActions.includes(action)) : [];
    });
    protected readonly typeHasUsage = computed(() => {
        const usage = this.type()?.usage;
        return !!usage && usage.assetCount + usage.batchCount > 0;
    });
    // Xem trước: FormGroup riêng, không lưu
    protected readonly previewGroup = new FormGroup({});

    protected readonly trackingModeLabel = trackingModeLabel
    protected readonly statusLabel = catalogStatusLabel
    protected readonly statusTone = catalogStatusTone;
    protected readonly dataTypeLabel = attributeDataTypeLabel;
    protected readonly typeActionLabels = ASSET_TYPE_ACTION_LABELS;
    protected readonly typeActionIcons = ASSET_TYPE_ACTION_ICONS;
    protected readonly attributeActionLabels = ATTRIBUTE_DEFINITION_ACTION_LABELS;
    protected readonly attributeActionIcons = ATTRIBUTE_ACTION_ICONS;
    protected readonly deleteAction = AssetTypeAction.DELETE;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly yesNo = YesNoLabel;
    protected readonly message = CatalogMessage;
    protected readonly usageSummary = usageSummary;
    protected readonly financeText = CatalogFinanceMessage;
    protected readonly warningTone = StatusTone.WARNING;

    constructor() {
        // 404 đã được interceptor toast
        this.store.load(this.typeId).subscribe({ error: () => void this.router.navigateByUrl(AppUrl.ASSET_TYPES) });
    }

    protected attributeMenuActions(definition: AttributeDefinitionResponse): AttributeDefinitionAction[] {
        return ATTRIBUTE_MENU_ACTIONS.filter((action) => definition.allowedActions.includes(action));
    }

    protected runTypeAction(action: AssetTypeAction): void {
        const type = this.type();
        if (!type) {
            return;
        }
        switch (action) {
            case AssetTypeAction.EDIT:
            case AssetTypeAction.CHANGE_TRACKING_MODE:
                this.typeActions.openForm(type, this.viewContainerRef).subscribe((result) => {
                    if (result !== undefined) {
                        this.store.reload();
                    }
                });
                return;
            case AssetTypeAction.DEACTIVATE:
                this.typeActions.deactivate(type).subscribe((outcome) => this.reloadIfNeeded(outcome));
                return;
            case AssetTypeAction.REACTIVATE:
                this.typeActions.reactivate(type).subscribe((outcome) => this.reloadIfNeeded(outcome));
                return;
            case AssetTypeAction.DELETE:
                this.typeActions.delete(type).subscribe((outcome) => {
                    if (outcome === ActionOutcome.DONE) {
                        void this.router.navigateByUrl(AppUrl.ASSET_TYPES);
                    } else {
                        this.reloadIfNeeded(outcome);
                    }
                });
                return;
            case AssetTypeAction.EDIT_FINANCE:
                this.openFinanceDialog();
                return;
        }
    }

    // Sửa đơn giá tham chiếu / số tháng khấu hao mặc định
    protected openFinanceDialog(): void {
        const type = this.type();
        if (!type) {
            return;
        }
        const data: AssetTypeFinanceDialogData = { type, save: (id, body) => this.store.updateFinance(id, body) };
        this.dialog
            .open<AssetTypeFinanceDialog, AssetTypeFinanceDialogData, AssetTypeFinanceResult>(
                AssetTypeFinanceDialog, appDialogConfig(data, DialogWidth.NARROW, this.viewContainerRef)
            )
            .afterClosed()
            .subscribe((result) => {
                // Lưu xong: store đã thay loại. null = quyền / dữ liệu vừa đổi -> nạp lại
                if (result === null) {
                    this.store.reload();
                }
            });
    }

    // definition vắng = thêm mới
    protected openAttributeDialog(definition?: AttributeDefinitionResponse): void {
        const data: AttributeDefinitionDialogData = {
            definition,
            nextDisplayOrder: this.store.nextDisplayOrder(),
            typeHasUsage: this.typeHasUsage(),
        };
        this.dialog
            .open<AttributeDefinitionDialog, AttributeDefinitionDialogData, boolean>(
                AttributeDefinitionDialog, appDialogConfig(data, DialogWidth.WIDE, this.viewContainerRef)
            )
            .afterClosed()
            .subscribe((changed) => {
                if (changed) {
                    this.store.reload();
                }
            });
    }

    protected runAttributeAction(action: AttributeDefinitionAction, definition: AttributeDefinitionResponse): void {
        switch (action) {
            case AttributeDefinitionAction.EDIT:
                this.openAttributeDialog(definition);
                return;
            case AttributeDefinitionAction.DEACTIVATE:
                this.confirmAttribute(action, definition, CatalogMessage.ATTRIBUTE_DEACTIVATE_TITLE,
                    CatalogMessage.ATTRIBUTE_DEACTIVATE_NOTE, CatalogMessage.ATTRIBUTE_DEACTIVATED,
                    () => this.store.deactivateDefinition(definition.id)
                );
                return;
            case AttributeDefinitionAction.REACTIVATE:
                this.confirmAttribute(action, definition, CatalogMessage.ATTRIBUTE_REACTIVATE_TITLE,
                    CatalogMessage.ATTRIBUTE_REACTIVATE_NOTE, CatalogMessage.ATTRIBUTE_REACTIVATED,
                    () => this.store.reactivateDefinition(definition.id)
                );
                return;
        }
    }

    private confirmAttribute(action: AttributeDefinitionAction, definition: AttributeDefinitionResponse, title: string,
                             note: string, successMessage: string, request: () => Observable<void>): void {
        const label = this.attributeActionLabels[action];
        confirmAndRun(this.dialog, this.toast, {
            title,
            message: `${label} thuộc tính ${confirmTarget(definition.label, definition.code)}? ${note}`,
            confirmLabel: label,
        }, request, successMessage).subscribe((outcome) => this.reloadIfNeeded(outcome));
    }

    private reloadIfNeeded(outcome: ActionOutcome): void {
        if (needsReload(outcome)) {
            this.store.reload();
        }
    }
}