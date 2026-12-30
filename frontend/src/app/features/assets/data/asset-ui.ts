import { ValidationErrors, ValidatorFn } from "@angular/forms";
import { AssetAction, AssetStatus, AssetTypeResponse, BatchAction } from "@api/models";
import { FieldErrorKey } from "@shared/forms/field-errors";
import { NumberErrorKey } from "@shared/forms/number-validators";
import { StatusTone } from "@shared/ui/status-chip/status-tone";

// Điểm ngắt - khớp _assets.scss
export enum AssetBreakpoint {
    PHONE = '(max-width: 599.98px)',
    TABLET = '(max-width: 1023.98px)',
}

// Khớp AssetFieldFormat / CreateBatchRequest của backend
export const SERIAL_MAX_LENGTH = 100;
export const LOCATION_MAX_LENGTH = 255;
export const BATCH_QUANTITY_MIN = 1;
export const BATCH_QUANTITY_MAX = 1_000_000;
// Sau "Thông tin chung", "Kỹ thuật" - chung cho trang tài sản và trang lô
export const FINANCE_TAB_INDEX = 2;

// Chữ hiện trong ô chọn loại (mat-select-trigger): chỉ tên. Không có trigger thì mat-select ghép
// chữ của cả option - tên và mã dính liền ("ServerSRV")
export function assetTypeNameOf(types: readonly AssetTypeResponse[], id: string | null): string {
    return types.find((type) => type.id === id)?.name ?? '';
}

export const SEARCH_DEBOUNCE_MS = 300;
export const DATE_FORMAT = 'dd/MM/yyyy';
export const DATE_TIME_FORMAT = 'dd/MM/yyyy HH:mm';

// Tab của trang danh sách - nằm trên query string
export enum AssetListTab {
    ASSETS = 'assets',
    BATCHES = 'batches',
}

export const ASSET_LIST_TAB_LABELS: Record<AssetListTab, string> = {
    [AssetListTab.ASSETS]: 'Tài sản cá biệt',
    [AssetListTab.BATCHES]: 'Tồn kho theo lô',
};

export const ASSET_STATUS_TONES: Record<AssetStatus, StatusTone> = {
    [AssetStatus.AVAILABLE]: StatusTone.SUCCESS,
    [AssetStatus.ALLOCATED]: StatusTone.INFO,
    [AssetStatus.IN_MAINTENANCE]: StatusTone.WARNING,
    [AssetStatus.RECALLED]: StatusTone.ERROR,
    [AssetStatus.DISPOSED]: StatusTone.MUTED,
};

// Nhãn ô của form nhập / sửa
export enum AssetFieldLabel {
    TYPE = 'Loại tài sản',
    NAME = 'Tên',
    SERIAL = 'Số serial',
    MANUFACTURER = 'Hãng sản xuất',
    SUPPLIER = 'Nhà cung cấp',
    WARRANTY = 'Hạn bảo hành',
    MANAGING_UNIT = 'Đơn vị quản lý',
    TECHNICAL_NOTE = 'Ghi chú kỹ thuật',
    QUANTITY = 'Số lượng nhập',
    LOCATION = 'Vị trí',
}

// Khóa lỗi riêng của form tài sản / lô
export enum AssetErrorKey {
    // Giá trị là câu lỗi tiếng Việt (lỗi nghiệp vụ từ server)
    REJECTED = 'rejected',
    BLANK = 'blank',
    INTEGER = NumberErrorKey.INTEGER,
}

// Động từ trong câu "Vui lòng ... <nhãn>"
export enum FieldVerb {
    INPUT = 'nhập',
    PICK = 'chọn',
}

// Khớp @NotBlank: chỉ có khoảng trắng là lỗi (chuỗi rỗng để required lo)
export const notBlank: ValidatorFn = (control) => {
    const value = control.value;
    return typeof value === 'string' && value.length > 0 && value.trim() === '' ? { [AssetErrorKey.BLANK]: true } : null;
};

export const integerValue: ValidatorFn = (control) => {
    const value = control.value;
    return value === null || value === '' || Number.isInteger(value) ? null : { [AssetErrorKey.INTEGER]: true };
};

// Một câu lỗi cho ô theo khóa lỗi ưu tiên
export function describeFieldError(errors: ValidationErrors | null, label: string, verb = FieldVerb.INPUT): string {
    if (!errors) {
        return '';
    }
    if (errors[AssetErrorKey.REJECTED]) {
        return errors[AssetErrorKey.REJECTED] as string;
    }
    if (errors['required']) {
        return `Vui lòng ${verb} ${label.toLowerCase()}`;
    }
    if (errors[AssetErrorKey.BLANK]) {
        return `${label} không được chỉ có khoảng trắng`;
    }
    if (errors['maxlength']) {
        return `${label} tối đa ${errors['maxlength'].requiredLength} ký tự`;
    }
    if (errors[AssetErrorKey.INTEGER]) {
        return `${label} phải là số nguyên`;
    }
    if (errors['min']) {
        return `${label} tối thiểu là ${errors['min'].min}`;
    }
    if (errors['max']) {
        return `${label} tối đa là ${errors['max'].max}`;
    }
    return errors[FieldErrorKey.SERVER] ? `${label} không hợp lệ` : '';
}

// Cột bảng tài sản - cột sắp xếp được mang đúng tên thuộc tính sort của server
export enum AssetColumn {
    CODE = 'code',
    NAME = 'name',
    SERIAL = 'serialNumber',
    TYPE = 'assetType',
    MANAGING_UNIT = 'managingUnit',
    SUPPLIER = 'supplier',
    WARRANTY = 'warrantyExpiryDate',
    STATUS = 'status',
    FINANCE = 'originalCost',
}

// Cột Tài chính đứng trước Trạng thái - desktop / iPad khi có ASSET_FINANCE_VIEW; điện thoại không có
export function assetColumnsWithFinance(columns: readonly AssetColumn[], showFinance: boolean): AssetColumn[] {
    if (!showFinance) {
        return [...columns];
    }
    const statusAt = columns.indexOf(AssetColumn.STATUS);
    const at = statusAt < 0 ? columns.length : statusAt;
    return [...columns.slice(0, at), AssetColumn.FINANCE, ...columns.slice(at)];
}

// TODO: Tab trang chi tiết - ?tab=finance mở thẳng tab Tài chính (widget phase 9 trỏ tới)
export enum AssetDetailTab {
    FINANCE = 'finance',
}

export const DESKTOP_ASSET_COLUMNS: AssetColumn[] = [
    AssetColumn.CODE, AssetColumn.NAME, AssetColumn.SERIAL, AssetColumn.TYPE,
    AssetColumn.MANAGING_UNIT, AssetColumn.SUPPLIER, AssetColumn.WARRANTY, AssetColumn.STATUS,
];
export const TABLET_ASSET_COLUMNS: AssetColumn[] = [
    AssetColumn.CODE, AssetColumn.NAME, AssetColumn.TYPE, AssetColumn.MANAGING_UNIT, AssetColumn.STATUS,
];
export const PHONE_ASSET_COLUMNS: AssetColumn[] = [AssetColumn.CODE, AssetColumn.NAME, AssetColumn.STATUS];

// Cột bảng nhóm lô - cột sắp xếp được khớp BatchGroupSortField
export enum BatchGroupColumn {
    TYPE = 'assetType',
    NAME = 'name',
    BATCH_COUNT = 'batchCount',
    QUANTITY = 'quantity',
    AVAILABLE = 'availableQuantity',
    ALLOCATED = 'allocatedQuantity',
    MAINTENANCE = 'maintainanceQuantity',
    RECALLED = 'recalledQuantity',
    DISPOSED = 'disposedQuantity',
    LATEST = 'latestCreatedAt',
    EXPAND = 'expand',
    // Dòng mở rộng liệt kê các lô
    DETAIL = 'detail',
}

export const DESKTOP_GROUP_COLUMNS: BatchGroupColumn[] = [
    BatchGroupColumn.TYPE, BatchGroupColumn.NAME, BatchGroupColumn.BATCH_COUNT, BatchGroupColumn.QUANTITY,
    BatchGroupColumn.AVAILABLE, BatchGroupColumn.ALLOCATED, BatchGroupColumn.MAINTENANCE,
    BatchGroupColumn.RECALLED, BatchGroupColumn.DISPOSED, BatchGroupColumn.LATEST, BatchGroupColumn.EXPAND,
];
export const TABLET_GROUP_COLUMNS: BatchGroupColumn[] = [
    BatchGroupColumn.NAME, BatchGroupColumn.BATCH_COUNT, BatchGroupColumn.QUANTITY,
    BatchGroupColumn.AVAILABLE, BatchGroupColumn.ALLOCATED, BatchGroupColumn.EXPAND,
];
export const PHONE_GROUP_COLUMNS: BatchGroupColumn[] = [
    BatchGroupColumn.NAME, BatchGroupColumn.QUANTITY, BatchGroupColumn.AVAILABLE, BatchGroupColumn.EXPAND,
];

// Nút đầu trang chi tiết - lọc tiếp theo allowedActions
export const ASSET_HEADER_ACTIONS: AssetAction[] = [AssetAction.EDIT, AssetAction.DELETE];
export const BATCH_HEADER_ACTIONS: BatchAction[] = [BatchAction.EDIT, BatchAction.DELETE];

export const ASSET_ACTION_ICONS: Record<AssetAction, string> = {
    [AssetAction.EDIT]: 'edit',
    [AssetAction.DELETE]: 'delete',
    [AssetAction.EDIT_FINANCE]: 'payments',
};

export const BATCH_ACTION_ICONS: Record<BatchAction, string> = {
    [BatchAction.EDIT]: 'edit',
    [BatchAction.CHANGE_QUANTITY]: 'pin',
    [BatchAction.DELETE]: 'delete',
    [BatchAction.EDIT_FINANCE]: 'payments',
};

// Một ô trong khối số lượng theo trạng thái của lô
export interface QuantityTile {
    label: string;
    value: number;
    // Lớp màu viền: quantity-tile-<tone>, rỗng = tổng
    toneClass: string;
}

// Ngày hôm nay theo giờ máy, dạng YYYY-MM-DD (so chuỗi được với LocalDate của server)
export function todayIso(): string {
    const now = new Date();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${now.getFullYear()}-${month}-${day}`;
}

export function isPastDate(value: string | null | undefined): boolean {
    return !!value && value < todayIso();
}

// Bộ đếm theo trạng thái - chung cho lô và nhóm lô
export interface BatchCounters {
    availableQuantity: number;
    allocatedQuantity: number;
    maintenanceQuantity: number;
    recalledQuantity: number;
    disposedQuantity: number;
}

// Thứ tự hiển thị các bộ đếm
export const COUNTER_STATUSES: AssetStatus[] = [
    AssetStatus.AVAILABLE,
    AssetStatus.ALLOCATED,
    AssetStatus.IN_MAINTENANCE,
    AssetStatus.RECALLED,
    AssetStatus.DISPOSED,
];

export function counterOf(counters: BatchCounters, status: AssetStatus): number {
    switch (status) {
        case AssetStatus.AVAILABLE:
            return counters.availableQuantity;
        case AssetStatus.ALLOCATED:
            return counters.allocatedQuantity;
        case AssetStatus.IN_MAINTENANCE:
            return counters.maintenanceQuantity;
        case AssetStatus.RECALLED:
            return counters.recalledQuantity;
        case AssetStatus.DISPOSED:
            return counters.disposedQuantity;
    }
}