import { BreakpointObserver } from "@angular/cdk/layout";
import { ChangeDetectionStrategy, Component, computed, effect, inject, untracked, ViewContainerRef } from "@angular/core";
import { takeUntilDestroyed, toSignal } from "@angular/core/rxjs-interop";
import { FormControl, ReactiveFormsModule } from "@angular/forms";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatDialog } from "@angular/material/dialog";
import { MatFormField, MatLabel, MatPrefix } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { MatMenu, MatMenuItem, MatMenuTrigger } from "@angular/material/menu";
import { PageEvent } from "@angular/material/paginator";
import { MatOption, MatSelect } from "@angular/material/select";
import { MatSort, MatSortHeader, Sort } from "@angular/material/sort";
import { MatTableModule } from "@angular/material/table";
import { ActivatedRoute, Router } from "@angular/router";
import { CatalogStatus, SupplierAction, SupplierResponse } from "@api/models";
import { SUPPLIER_ACTION_LABELS } from "@core/i18n/labels.vi";
import { CatalogMessage, confirmTarget, usageSummary } from "../../catalog-messages";
import { CatalogBreakpoint, catalogStatusLabel, catalogStatusTone, DESKTOP_SUPPLIER_COLUMNS, PHONE_SUPPLIER_COLUMNS, SUPPLIER_ACTION_ICONS, SUPPLIER_MENU_ACTIONS, SupplierColumn } from "../../data/catalog-ui";
import { hasSupplierFilter, readSupplierListQuery, SupplierListQuery, toSupplierListParams } from "../../data/supplier-list-query";
import { SuppliersStore } from "../../data/suppliers.store";
import { parseSort, toSortParam } from "@shared/table/server-table/page-query.model";
import { ServerTable } from "@shared/table/server-table/server-table";
import { ConfirmDialogData, ConfirmTone } from "@shared/ui/confirm-dialog/confirm-dialog.model";
import { appDialogConfig, DialogWidth } from "@shared/ui/dialog/app-dialog-config";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { ToastService } from "@shared/ui/toast/toast.service";
import { debounceTime, distinctUntilChanged, map, Observable } from "rxjs";
import { SupplierFormDialog } from "../../components/supplier-form-dialog/supplier-form-dialog";
import { SupplierFormDialogData } from "../../components/supplier-form-dialog/supplier-form-dialog.model";
import { confirmAndRun, needsReload } from "@shared/ui/confirm-dialog/confirm-and-run";

// Chờ người dùng gõ xong mới lọc
const SEARCH_DEBOUNCE_MS = 300;

// Phân trang phía server; bộ lọc nằm trên query string (khuôn trang Người dùng)
@Component({
    selector: 'app-supplier-list-page',
    imports: [
        ReactiveFormsModule,
        MatTableModule,
        MatSort,
        MatSortHeader,
        MatFormField,
        MatLabel,
        MatPrefix,
        MatInput,
        MatSelect,
        MatOption,
        MatIcon,
        MatButton,
        MatIconButton,
        MatMenu,
        MatMenuItem,
        MatMenuTrigger,
        ServerTable,
        StatusChip,
    ],
    templateUrl: './supplier-list-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [SuppliersStore],
})
export class SupplierListPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly store = inject(SuppliersStore);
    private readonly dialog = inject(MatDialog);
    private readonly toast = inject(ToastService);
    private readonly viewContainerRef = inject(ViewContainerRef);

    protected readonly isPhone = toSignal(
        inject(BreakpointObserver).observe(CatalogBreakpoint.PHONE).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    protected readonly query = toSignal(this.route.queryParamMap.pipe(map(readSupplierListQuery)), { requireSync: true });
    protected readonly searchControl = new FormControl(this.query().q, { nonNullable: true });
    protected readonly sort = computed(() => parseSort(this.query().sort));
    protected readonly columns = computed(() => (this.isPhone() ? PHONE_SUPPLIER_COLUMNS : DESKTOP_SUPPLIER_COLUMNS));
    protected readonly suppliers = this.store.suppliers;
    protected readonly total = this.store.total;
    protected readonly loading = this.store.loading;
    protected readonly hasFilter = computed(() => hasSupplierFilter(this.query()));
    // Danh mục rỗng (không lọc) -> ghi chú "cần ít nhất một nhà cung cấp"
    protected readonly emptyText = computed(() =>
        this.hasFilter() ? CatalogMessage.SUPPLIER_NO_MATCH : CatalogMessage.SUPPLIER_EMPTY_NOTE);

    protected readonly Column = SupplierColumn;
    protected readonly statuses = Object.values(CatalogStatus);
    protected readonly statusLabel = catalogStatusLabel;
    protected readonly statusTone = catalogStatusTone;
    protected readonly actionLabels = SUPPLIER_ACTION_LABELS;
    protected readonly actionIcons = SUPPLIER_ACTION_ICONS;
    protected readonly deleteAction = SupplierAction.DELETE;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly usageSummary = usageSummary;

    constructor() {
        // Query string đổi (lọc, phân trang, F5, quay lại) -> nạp lại
        effect(() => {
            const query = this.query();
            untracked(() => this.store.load(query));
        });
        this.searchControl.valueChanges
            .pipe(debounceTime(SEARCH_DEBOUNCE_MS), distinctUntilChanged(), takeUntilDestroyed())
            .subscribe((q) => this.navigate({ q, page: 0 }));
    }

    protected onStatusChange(status: CatalogStatus | null): void {
        this.navigate({ status, page: 0 });
    }

    protected onPage(event: PageEvent): void {
        this.navigate({ page: event.pageIndex, size: event.pageSize });
    }

    protected onSort(sort: Sort): void {
        this.navigate({ sort: toSortParam(sort), page: 0 });
    }

    protected clearFilters(): void {
        this.searchControl.setValue('', { emitEvent: false });
        this.navigate({ q: '', status: null, page: 0 });
    }

    // Menu dưng CHỈ từ allowedActions
    protected menuActions(supplier: SupplierResponse): SupplierAction[] {
        return SUPPLIER_MENU_ACTIONS.filter((action) => supplier.allowedActions.includes(action));
    }

    // supplier vắng = thêm mới
    protected openForm(supplier?: SupplierResponse): void {
        this.dialog
            .open<SupplierFormDialog, SupplierFormDialogData, boolean>(
                SupplierFormDialog, appDialogConfig({ supplier }, DialogWidth.WIDE, this.viewContainerRef)
            )
            .afterClosed()
            .subscribe((changed) => {
                if (changed) {
                    this.store.reload();
                }
            });
    }

    protected run(action: SupplierAction, supplier: SupplierResponse): void {
        const target = confirmTarget(supplier.name, supplier.code);
        switch (action) {
            case SupplierAction.EDIT:
                this.openForm(supplier);
                return;
            case SupplierAction.DEACTIVATE:
                this.confirm({
                    title: CatalogMessage.SUPPLIER_DEACTIVATE_TITLE,
                    message: `Ngừng dùng nhà cung cấp ${target}? ${CatalogMessage.SUPPLIER_DEACTIVATE_NOTE}`,
                    confirmLabel: this.actionLabels[action],
                }, () => this.store.deactivate(supplier.id), CatalogMessage.SUPPLIER_DEACTIVATED);
                return;
            case SupplierAction.REACTIVATE:
                this.confirm({
                    title: CatalogMessage.SUPPLIER_REACTIVATE_TITLE,
                    message: `Kích hoạt lại nhà cung cấp ${target}? ${CatalogMessage.REACTIVATE_NOTE}`,
                    confirmLabel: this.actionLabels[action],
                }, () => this.store.reactivate(supplier.id), CatalogMessage.SUPPLIER_REACTIVATED);
                return;
            case SupplierAction.DELETE:
                // 422 SUPPLIER_IN_USE: interceptor toast câu đã kèm gọi ý "hãy dùng Ngừng dùng"
                this.confirm({
                    title: CatalogMessage.SUPPLIER_DELETE_TITLE,
                    message: `Xóa vĩnh viễn nhà cung cấp ${target}? ${CatalogMessage.SUPPLIER_DELETE_NOTE}`,
                    confirmLabel: this.actionLabels[action],
                    tone: ConfirmTone.DANGER,
                }, () => this.store.delete(supplier.id), CatalogMessage.SUPPLIER_DELETED);
                return;
        }
    }

    private confirm(data: ConfirmDialogData, request: () => Observable<void>, successMessage: string): void {
        confirmAndRun(this.dialog, this.toast, data, request, successMessage).subscribe((outcome) => {
            if (needsReload(outcome)) {
                this.store.reload();
            }
        });
    }

    private navigate(patch: Partial<SupplierListQuery>): void {
        void this.router.navigate([], {
            relativeTo: this.route,
            queryParams: toSupplierListParams({ ...this.query(), ...patch }),
        });
    }
}