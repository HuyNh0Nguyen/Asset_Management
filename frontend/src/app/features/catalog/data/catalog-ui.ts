import { AssetTypeAction, AttributeDataType, AttributeDefinitionAction, CatalogStatus, SupplierAction, TrackingMode } from "@api/models";
import { ATTRIBUTE_DATA_TYPE_LABELS, CATALOG_STATUS_LABELS, TRACKING_MODE_LABELS } from "@core/i18n/labels.vi";
import { StatusTone } from "@shared/ui/status-chip/status-tone";

// Định dạng - khớp CatalogFieldFormat của backend (server vẫn là chuẩn)
export const ASSET_TYPE_CODE_PATTERN = /^[A-Z0-9]+$/;
export const ASSET_TYPE_CODE_MAX_LENGTH = 20;
export const ATTRIBUTE_CODE_PATTERN = /^[a-z][a-z0-9_]*$/;
export const ATTRIBUTE_CODE_MAX_LENGTH = 50;
export const MEASURE_UNIT_MAX_LENGTH = 50;
export const OPTION_MAX_COUNT = 100;
export const TAX_CODE_PATTERN = /^[0-9]{10}(-[0-9]{3})?$/;
export const NON_NEGATIVE_INTEGER_PATTERN = /^[0-9]+$/;
// Thứ tự hiển thị gợi ý khi thêm: max + 10
export const DISPLAY_ORDER_STEP = 10;
// fieldErrors của lựa chọn: options[<i>].code | options[<i>].label
export const OPTION_FIELD_PATTERN = /^options\[(\d+)\]\.(code|label)$/;

// Điện thoại ẩn bớt cột - khớp mốc 599.98px trong styles
export enum CatalogBreakpoint {
    PHONE = '(max-width: 599.98px)',
}

export const CATALOG_STATUS_TONES: Record<CatalogStatus, StatusTone> = {
    [CatalogStatus.ACTIVE]: StatusTone.SUCCESS,
    [CatalogStatus.INACTIVE]: StatusTone.MUTED,
};

export const TRACKING_MODE_HINTS: Record<TrackingMode, string> = {
    [TrackingMode.SERIAL]: 'Mỗi chiếc một mã, một số serial riêng (laptop, xe, máy chiếu...)',
    [TrackingMode.QUANTITY]: 'Quản lý theo lô và số lượng, không theo dõi từng chiếc (ghế, chuột...)',
};

export const ASSET_TYPE_ACTION_ICONS: Record<AssetTypeAction, string> = {
    [AssetTypeAction.EDIT]: 'edit',
    [AssetTypeAction.CHANGE_TRACKING_MODE]: 'swap_horiz',
    [AssetTypeAction.DEACTIVATE]: 'block',
    [AssetTypeAction.REACTIVATE]: 'restart_alt',
    [AssetTypeAction.DELETE]: 'delete',
    [AssetTypeAction.EDIT_FINANCE]: 'payments',
};

// CHANGE_TRACKING_MODE nằm trong hộp thoại sửa, không lên menu; xóa luôn cuối
export const ASSET_TYPE_MENU_ACTIONS: readonly AssetTypeAction[] = [
    AssetTypeAction.EDIT,
    AssetTypeAction.DEACTIVATE,
    AssetTypeAction.REACTIVATE,
    AssetTypeAction.DELETE,
];

export const ATTRIBUTE_ACTION_ICONS: Record<AttributeDefinitionAction, string> = {
    [AttributeDefinitionAction.EDIT]: 'edit',
    [AttributeDefinitionAction.DEACTIVATE]: 'block',
    [AttributeDefinitionAction.REACTIVATE]: 'restart_alt',
};

export const ATTRIBUTE_MENU_ACTIONS: readonly AttributeDefinitionAction[] = [
    AttributeDefinitionAction.EDIT,
    AttributeDefinitionAction.DEACTIVATE,
    AttributeDefinitionAction.REACTIVATE,
];

export const SUPPLIER_ACTION_ICONS: Record<SupplierAction, string> = {
    [SupplierAction.EDIT]: 'edit',
    [SupplierAction.DEACTIVATE]: 'block',
    [SupplierAction.REACTIVATE]: 'restart_alt',
    [SupplierAction.DELETE]: 'delete',
};

export const SUPPLIER_MENU_ACTIONS: readonly SupplierAction[] = [
    SupplierAction.EDIT,
    SupplierAction.DEACTIVATE,
    SupplierAction.REACTIVATE,
    SupplierAction.DELETE,
];

// ---------- cột bảng ----------
export enum AssetTypeColumn {
    CODE = 'code',
    NAME = 'name',
    TRACKING_MODE = 'trackingMode',
    ATTRIBUTES = 'attributes',
    USAGE = 'usage',
    REFERENCE_UNIT_PRICE = 'referenceUnitPrice',
    STATUS = 'status',
    ACTIONS = 'actions',
}

// Cột Đơn giá tham chiếu đứng trước Trạng thái; điện thoại không có
export function assetTypeColumnsWithPrice(columns: readonly AssetTypeColumn[], showPrice: boolean): AssetTypeColumn[] {
    if (!showPrice) {
        return [...columns];
    }
    const statusAt = columns.indexOf(AssetTypeColumn.STATUS);
    const at = statusAt < 0 ? columns.length : statusAt;
    return [...columns.slice(0, at), AssetTypeColumn.REFERENCE_UNIT_PRICE, ...columns.slice(at)];
}

export const DESKTOP_ASSET_TYPE_COLUMNS: readonly AssetTypeColumn[] = [
    AssetTypeColumn.CODE, AssetTypeColumn.NAME, AssetTypeColumn.TRACKING_MODE, AssetTypeColumn.ATTRIBUTES,
    AssetTypeColumn.USAGE, AssetTypeColumn.STATUS, AssetTypeColumn.ACTIONS,
];
export const PHONE_ASSET_TYPE_COLUMNS: readonly AssetTypeColumn[] = [
    AssetTypeColumn.NAME, AssetTypeColumn.STATUS, AssetTypeColumn.ACTIONS,
];

export enum AttributeColumn {
    ORDER = 'order',
    LABEL = 'label',
    CODE = 'code',
    DATA_TYPE = 'dataType',
    REQUIRED = 'required',
    DEADLINE = 'deadline',
    STATUS = 'status',
    ACTIONS = 'actions',
}

export const DESKTOP_ATTRIBUTE_COLUMNS: readonly AttributeColumn[] = [
    AttributeColumn.ORDER, AttributeColumn.LABEL, AttributeColumn.CODE, AttributeColumn.DATA_TYPE,
    AttributeColumn.REQUIRED, AttributeColumn.DEADLINE, AttributeColumn.STATUS, AttributeColumn.ACTIONS,
];
export const PHONE_ATTRIBUTE_COLUMNS: readonly AttributeColumn[] = [
    AttributeColumn.LABEL, AttributeColumn.DATA_TYPE, AttributeColumn.ACTIONS,
];

// CODE / NAME trùng tên trường sort của backend (SupplierAttribute) - mat-sort-header dùng id cột
export enum SupplierColumn {
    CODE = 'code',
    NAME = 'name',
    TAX_CODE = 'taxCode',
    CONTACT = 'contact',
    USAGE = 'usage',
    STATUS = 'status',
    ACTIONS = 'actions',
}

export const DESKTOP_SUPPLIER_COLUMNS: readonly SupplierColumn[] = [
    SupplierColumn.CODE, SupplierColumn.NAME, SupplierColumn.TAX_CODE, SupplierColumn.CONTACT,
    SupplierColumn.USAGE, SupplierColumn.STATUS, SupplierColumn.ACTIONS,
];
export const PHONE_SUPPLIER_COLUMNS: readonly SupplierColumn[] = [
    SupplierColumn.NAME, SupplierColumn.STATUS, SupplierColumn.ACTIONS,
];

// ---------- tên trường trong fieldErrors của 400 ----------
export enum AssetTypeFormField {
    CODE = 'code',
    NAME = 'name',
    DESCRIPTION = 'description',
    TRACKING_MODE = 'trackingMode',
}

// *_VALID / OPTION_CODES_UNIQUE = @AssertTrue của request
export enum AttributeFormField {
    CODE = 'code',
    LABEL = 'label',
    DATA_TYPE = 'dataType',
    MEASURE_UNIT = 'measureUnit',
    DISPLAY_ORDER = 'displayOrder',
    OPTIONS = 'options',
    MEASURE_UNIT_VALID = 'measureUnitValid',
    OPTIONS_VALID = 'optionsValid',
    DEADLINE_TRACKED_VALID = 'deadlineTrackedValid',
    OPTION_CODES_UNIQUE = 'optionCodesUnique',
}

export enum SupplierFormField {
    CODE = 'code',
    NAME = 'name',
    TAX_CODE = 'taxCode',
    CONTACT_NAME = 'contactName',
    PHONE_NUMBER = 'phoneNumber',
    EMAIL = 'email',
    ADDRESS = 'address',
}

// Khóa lỗi gắn lên ô form
export enum CatalogFormErrorKey {
    DUPLICATE = 'duplicate',
    SERVER = 'server',
}

// Trường tùy chọn: rỗng -> không gửi
export function optionalText(value: string): string | undefined {
    return value.trim() || undefined;
}

// Tra nhãn trong ô bảng
// Biến let của *matCellDef có kiểu any
export function catalogStatusLabel(status: CatalogStatus): string {
    return CATALOG_STATUS_LABELS[status];
}

export function catalogStatusTone(status: CatalogStatus): StatusTone {
    return CATALOG_STATUS_TONES[status];
}

export function trackingModeLabel(mode: TrackingMode): string {
    return TRACKING_MODE_LABELS[mode];
}

export function attributeDataTypeLabel(dataType: AttributeDataType): string {
    return ATTRIBUTE_DATA_TYPE_LABELS[dataType];
}