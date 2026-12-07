import { inject, Injectable, ViewContainerRef } from "@angular/core";
import { AssetTypesStore } from "./asset-types.store";
import { MatDialog } from "@angular/material/dialog";
import { ToastService } from "@shared/ui/toast/toast.service";
import { AssetTypeAction, AssetTypeResponse } from "@api/models";
import { Observable } from "rxjs";
import { appDialogConfig, DialogWidth } from "@shared/ui/dialog/app-dialog-config";
import { CatalogActionOutcome, confirmAndRun } from "./catalog-action";
import { CatalogMessage, confirmTarget } from "../catalog-messages";
import { ASSET_TYPE_ACTION_LABELS } from "@core/i18n/labels.vi";
import { ConfirmTone } from "@shared/ui/confirm-dialog/confirm-dialog.model";
import { AssetTypeFormDialog } from "../components/asset-type-form-dialog/asset-type-form-dialog";
import { AssetTypeFormDialogData, AssetTypeFormResult } from "../components/asset-type-form-dialog/asset-type-form-dialog.model";

// Luồng thao tác trên loại dùng chung cho trang danh sách và trang chi tiết
@Injectable()
export class AssetTypeActions {

    private readonly store = inject(AssetTypesStore);
    private readonly dialog = inject(MatDialog);
    private readonly toast = inject(ToastService);

    // viewContainerRef: hộp thoại lấy được AssetTypesStore của route
    openForm(type: AssetTypeResponse | undefined, viewContainerRef: ViewContainerRef): Observable<AssetTypeFormResult | undefined> {
        return this.dialog
            .open<AssetTypeFormDialog, AssetTypeFormDialogData, AssetTypeFormResult>(
                AssetTypeFormDialog, appDialogConfig({ type }, DialogWidth.MEDIUM, viewContainerRef)
            )
            .afterClosed();
    }

    deactivate(type: AssetTypeResponse): Observable<CatalogActionOutcome> {
        return confirmAndRun(this.dialog, this.toast, {
            title: CatalogMessage.ASSET_TYPE_DEACTIVATE_TITLE,
            message: `Ngừng dùng loại ${confirmTarget(type.name, type.code)}? ${CatalogMessage.ASSET_TYPE_DEACTIVATE_NOTE}`,
            confirmLabel: ASSET_TYPE_ACTION_LABELS[AssetTypeAction.DEACTIVATE],
        }, () => this.store.deactivate(type.id), CatalogMessage.ASSET_TYPE_DEACTIVATED);
    }

    reactivate(type: AssetTypeResponse): Observable<CatalogActionOutcome> {
        return confirmAndRun(this.dialog, this.toast, {
            title: CatalogMessage.ASSET_TYPE_REACTIVATE_TITLE,
            message: `Kích hoạt lại loại ${confirmTarget(type.name, type.code)}? ${CatalogMessage.REACTIVATE_NOTE}`,
            confirmLabel: ASSET_TYPE_ACTION_LABELS[AssetTypeAction.REACTIVATE],
        }, () => this.store.reactivate(type.id), CatalogMessage.ASSET_TYPE_REACTIVATED);
    }

    delete(type: AssetTypeResponse): Observable<CatalogActionOutcome> {
        return confirmAndRun(this.dialog, this.toast, {
            title: CatalogMessage.ASSET_TYPE_DELETE_TITLE,
            message: `Xóa vĩnh viễn loại ${confirmTarget(type.name, type.code)}? ${CatalogMessage.ASSET_TYPE_DELETE_NOTE}`,
            confirmLabel: ASSET_TYPE_ACTION_LABELS[AssetTypeAction.DELETE],
            tone: ConfirmTone.DANGER,
        }, () => this.store.delete(type.id), CatalogMessage.ASSET_TYPE_DELETED);
    }
}