import { AssetFinanceResponse, AssetTypeResponse, BatchFinanceResponse, DepreciationResponse, UpdateAssetFinanceRequest, UpdateBatchFinanceRequest } from "@api/models";
import { FinanceMessage } from "../finance-messages";

// Đích tài chính: tài sản cá biệt (nguyên giá) | lô (đơn giá)
export enum FinanceKind {
    ASSET = 'asset',
    BATCH = 'batch',
}

export type FinanceResponse = AssetFinanceResponse | BatchFinanceResponse;

// Dạng chung cho panel / ô bảng / form; cost = nguyên giá | đơn giá
export interface FinanceSummary {
    cost: number | null;
    depreciationStartDate: string | null;
    depreciationMonths: number | null;
    invoiceNumber: string | null;
    // Chỉ lô
    depreciableUnits: number | null;
    depreciableCost: number | null;
    depreciation: DepreciationResponse | null;
}

// So bằng null cho cả undefined lẫn null (trường không REQUIRED trong OpenAPI)
export function toFinanceSummary(kind: FinanceKind, finance: FinanceResponse): FinanceSummary {
    const common = {
        depreciationStartDate: finance.depreciationStartDate ?? null,
        depreciationMonths: finance.depreciationMonths ?? null,
        invoiceNumber: finance.invoiceNumber ?? null,
        depreciation: finance.depreciation ?? null,
    };
    if (kind === FinanceKind.BATCH) {
        const batch = finance as BatchFinanceResponse;
        return {
            ...common,
            cost: batch.unitCost ?? null,
            depreciableUnits: batch.depreciableUnits,
            depreciableCost: batch.depreciableCost ?? null,
        };
    }
    const asset = finance as AssetFinanceResponse;
    return { ...common, cost: asset.originalCost ?? null, depreciableUnits: null, depreciableCost: null };
}

// Nhãn ô / dòng tài chính
export enum FinanceFieldLabel {
    ORIGINAL_COST = 'Nguyên giá',
    UNIT_COST = 'Đơn giá',
    START_DATE = 'Ngày bắt đầu khấu hao',
    MONTHS = 'Số tháng khấu hao',
    INVOICE = 'Số hóa đơn',
    DEPRECIABLE_UNITS = 'Số đơn vị tính khấu hao',
    DEPRECIABLE_COST = 'Giá trị tính khấu hao',
    MONTHLY = 'Khấu hao hằng tháng',
    DEPRECIATED = 'Đã khấu hao',
    ACCUMULATED = 'Khấu hao lũy kế',
    RESIDUAL = 'Giá trị còn lại',
}

export function costLabelOf(kind: FinanceKind): FinanceFieldLabel {
    return kind === FinanceKind.BATCH ? FinanceFieldLabel.UNIT_COST : FinanceFieldLabel.ORIGINAL_COST;
}

export function isFullyDepreciated(summary: FinanceSummary): boolean {
    return summary.depreciation !== null && summary.depreciationMonths !== null
        && summary.depreciation.depreciatedMonths >= summary.depreciationMonths;
}

// Thiếu gì để tính khấu hao - hiện cạnh "Chưa đủ thông tin tài chính"
export function incompleteReasonOf(summary: FinanceSummary, disposed: boolean): FinanceMessage {
    if (summary.depreciationStartDate === null) {
        return FinanceMessage.MISSING_START;
    }
    if (summary.depreciationMonths === null) {
        return FinanceMessage.MISSING_MONTHS;
    }
    return disposed ? FinanceMessage.MISSING_DISPOSAL_DATE : FinanceMessage.INCOMPLETE;
}

// Giá trị form - trang đổi sang body đúng tên trường tiền
export interface FinanceFormValue {
    cost: number;
    depreciationStartDate: string | null;
    depreciationMonths: number | null;
    invoiceNumber: string | null;
}

// undefined = vắng trong JSON -> server lưu NULL (PUT thay trọn nhóm)
export function toAssetFinanceRequest(value: FinanceFormValue): UpdateAssetFinanceRequest {
    return {
        originalCost: value.cost,
        depreciationStartDate: value.depreciationStartDate ?? undefined,
        depreciationMonths: value.depreciationMonths ?? undefined,
        invoiceNumber: value.invoiceNumber ?? undefined,
    };
}

export function toBatchFinanceRequest(value: FinanceFormValue): UpdateBatchFinanceRequest {
    return {
        unitCost: value.cost,
        depreciationStartDate: value.depreciationStartDate ?? undefined,
        depreciationMonths: value.depreciationMonths ?? undefined,
        invoiceNumber: value.invoiceNumber ?? undefined,
    };
}

// Gợi ý số tháng = mặc định của loại; không xem được tài chính loại -> null
export function defaultMonthsOf(types: readonly AssetTypeResponse[], typeId: string | null | undefined): number | null {
    return types.find((type) => type.id === typeId)?.finance?.defaultDepreciationMonths ?? null;
}

// 'YYYY-MM-DDTHH:mm:ss' -> 'YYYY-MM-DD' (ngày nhập lô làm gợi ý ngày bắt đầu)
export function dateOnly(value: string | null | undefined): string | null {
    return value ? value.slice(0, 10) : null;
}

// Phần hiển thị của ô bảng: gộp (tài sản) hoặc tách hai cột (bảng lô mở rộng)
export enum FinanceCellPart {
    ALL = 'all',
    COST = 'cost',
    RESIDUAL = 'residual',
}

export enum FinanceRecordedLabel {
    ALL = 'Tất cả',
    RECORDED = 'Đã ghi nhận',
    NOT_RECORDED = 'Chưa ghi nhận',
}

export interface FinanceRecordedOption {
    value: boolean | null;
    label: FinanceRecordedLabel;
}

export const FINANCE_RECORDED_OPTIONS: FinanceRecordedOption[] = [
    { value: null, label: FinanceRecordedLabel.ALL },
    { value: true, label: FinanceRecordedLabel.RECORDED },
    { value: false, label: FinanceRecordedLabel.NOT_RECORDED },
];