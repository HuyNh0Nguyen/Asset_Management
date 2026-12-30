import { ChangeDetectionStrategy, Component, computed, effect, input, output, untracked } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { FormControl, ReactiveFormsModule } from "@angular/forms";
import { MatButton } from "@angular/material/button";
import { MatFormField, MatLabel, MatPrefix } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { MatOption, MatSelect, MatSelectTrigger } from "@angular/material/select";
import { AssetStatus, AssetTypeResponse, AttributeDefinitionResponse, CatalogStatus, OrgUnitNodeResponse, SupplierOptionResponse, TrackingMode } from "@api/models";
import { ASSET_STATUS_LABELS, CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AssetListFilterPatch, AssetListQuery, EMPTY_ASSET_FILTER, hasActiveFilters } from "../../data/asset-list-query";
import { AssetFieldLabel, AssetListTab, assetTypeNameOf, SEARCH_DEBOUNCE_MS } from "../../data/asset-ui";
import { AttributeFilter } from "@shared/forms/attribute-filter/attribute-filter";
import { AttributeCriterion } from "@shared/forms/attribute-filter/attribute-filter.model";
import { OrgUnitPicker } from "@shared/forms/org-unit-picker/org-unit-picker";
import { OrgUnitPickerMode } from "@shared/forms/org-unit-picker/org-unit-picker.model";
import { SupplierPicker } from "@shared/forms/supplier-picker/supplier-picker";
import { SupplierPickerMode } from "@shared/forms/supplier-picker/supplier-picker.model";
import { debounceTime, map } from "rxjs";
import { DateField } from "@shared/forms/date-field/date-field";
import { FinanceFilter } from "../finance-filter/finance-filter";

// Nhãn riêng của thanh lọc
enum FilterLabel {
    SEARCH_ASSETS = 'Tìm mã, tên, serial',
    SEARCH_BATCHES = 'Tìm mã lô, tên lô',
    // Tab lô: lọc nhóm còn số lượng ở trạng thái đã chọn
    STATUS = 'Trạng thái',
    ALL = 'Tất cả',
    WARRANTY_FROM = 'Hết bảo hành từ ngày',
    WARRANTY_TO = 'Đến ngày',
    CLEAR = 'Xóa bộ lọc',
}

function syncControl<T>(control: FormControl<T>, value: T): void {
    if (control.value !== value) {
        control.setValue(value, { emitEvent: false });
    }
}

// Bộ lọc chung hai tab. Chỉ phát thay đổi - trang ghi lên URL rồi đọc lại (URL là nguồn sự thật)
@Component({
    selector: 'app-asset-filter-bar',
    imports: [ReactiveFormsModule, MatFormField, MatLabel, MatPrefix, MatInput, MatSelect, MatSelectTrigger, MatOption, MatButton, MatIcon, OrgUnitPicker, SupplierPicker, AttributeFilter, DateField, FinanceFilter],
    templateUrl: './asset-filter-bar.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AssetFilterBar {

    readonly query = input.required<AssetListQuery>();
    readonly assetTypes = input.required<readonly AssetTypeResponse[]>();
    readonly suppliers = input.required<readonly SupplierOptionResponse[]>();
    readonly orgUnits = input.required<readonly OrgUnitNodeResponse[]>();
    // Định nghĩa thuộc tính của loại đang lọc
    readonly definitions = input<readonly AttributeDefinitionResponse[]>([]);
    // Có ASSET_FINANCE_VIEW - thiếu quyền mà gửi financeRecorded thì server trả 403
    readonly showFinance = input(false);
    readonly filterChange = output<AssetListFilterPatch>();

    protected readonly searchControl = new FormControl('', { nonNullable: true });
    protected readonly unitControl = new FormControl<string | null>(null);
    protected readonly supplierControl = new FormControl<string | null>(null);
    protected readonly warrantyFromControl = new FormControl<string | null>(null);
    protected readonly warrantyToControl = new FormControl<string | null>(null);

    protected readonly isAssetTab = computed(() => this.query().tab === AssetListTab.ASSETS);
    protected readonly searchLabel = computed(() => (this.isAssetTab() ? FilterLabel.SEARCH_ASSETS : FilterLabel.SEARCH_BATCHES));
    // Chỉ loại đúng phương thức của tab
    protected readonly typeOptions = computed(() => {
        const mode = this.isAssetTab() ? TrackingMode.SERIAL : TrackingMode.QUANTITY;
        return this.assetTypes().filter((type) => type.trackingMode === mode);
    });
    protected readonly selectedTypeName = computed(() => assetTypeNameOf(this.assetTypes(), this.query().assetTypeId));
    protected readonly hasFilters = computed(() => hasActiveFilters(this.query()));
    // Hàng phụ: hạn bảo hành (tab tài sản), ô Tài chính (cả hai tab), thuộc tính, nút xóa
    protected readonly showMoreRow = computed(() =>
        this.isAssetTab() || this.showFinance() || !!this.query().assetTypeId || this.hasFilters());

    protected readonly label = FilterLabel;
    protected readonly fieldLabel = AssetFieldLabel;
    protected readonly statuses = Object.values(AssetStatus);
    protected readonly statusLabels = ASSET_STATUS_LABELS;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly inactiveSuffix = ` · ${CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE]}`;
    protected readonly unitMode = OrgUnitPickerMode.FILTER;
    protected readonly supplierMode = SupplierPickerMode.FILTER;

    constructor() {
        // URL -> ô nhập (quay lại, xóa bộ lọc); emitEvent false để không phát ngược
        effect(() => {
            const { q, managingUnitId, supplierId, warrantyFrom, warrantyTo } = this.query();
            untracked(() => {
                syncControl(this.searchControl, q);
                syncControl(this.unitControl, managingUnitId);
                syncControl(this.supplierControl, supplierId);
                syncControl(this.warrantyFromControl, warrantyFrom);
                syncControl(this.warrantyToControl, warrantyTo);
            });
        });
        this.searchControl.valueChanges
            .pipe(debounceTime(SEARCH_DEBOUNCE_MS), map((value) => value.trim()), takeUntilDestroyed())
            .subscribe((q) => {
                if (q !== this.query().q.trim()) {
                    this.filterChange.emit({ q });
                }
            });
        this.unitControl.valueChanges.pipe(takeUntilDestroyed())
            .subscribe((managingUnitId) => this.filterChange.emit({ managingUnitId }));
        this.supplierControl.valueChanges.pipe(takeUntilDestroyed())
            .subscribe((supplierId) => this.filterChange.emit({ supplierId }));
        // Ngày gõ dở / ngoài khoảng (control không hợp lệ) -> chưa lọc
        this.warrantyFromControl.valueChanges.pipe(takeUntilDestroyed()).subscribe((warrantyFrom) => {
            if (this.warrantyFromControl.valid && warrantyFrom !== this.query().warrantyFrom) {
                this.filterChange.emit({ warrantyFrom });
            }
        });
        this.warrantyToControl.valueChanges.pipe(takeUntilDestroyed()).subscribe((warrantyTo) => {
            if (this.warrantyToControl.valid && warrantyTo !== this.query().warrantyTo) {
                this.filterChange.emit({ warrantyTo });
            }
        });
    }

    // Đổi loại thì điều kiện thuộc tính cũ hết nghĩa
    protected selectType(assetTypeId: string | null): void {
        this.filterChange.emit({ assetTypeId, attr: [] });
    }

    protected selectStatus(status: AssetStatus | null): void {
        this.filterChange.emit({ status });
    }

    protected selectFinanceRecorded(financeRecorded: boolean | null): void {
        this.filterChange.emit({ financeRecorded });
    }

    protected setCriteria(attr: AttributeCriterion[]): void {
        this.filterChange.emit({ attr });
    }

    protected clear(): void {
        this.filterChange.emit(EMPTY_ASSET_FILTER);
    }
}