import { FinanceFormValue, FinanceKind, FinanceSummary } from "../../data/finance-ui";
import { Observable } from "rxjs";

export enum FinanceFormResult {
    SAVED = 'saved',
    // Trạng thái / quyền đã đổi ở nơi khác - bên gọi nạp lại
    STALE = 'stale',
    NOT_FOUND = 'notFound',
}

// Trang truyền vào: tài sản / lô gọi store của mình (khác tên trường tiền)
export type FinanceSaveFn = (id: string, value: FinanceFormValue) => Observable<unknown>;

export interface FinanceFormDialogData {
    kind: FinanceKind;
    targetId: string;
    summary: FinanceSummary;
    // Gợi ý điền sẵn - chỉ dùng khi ô đang trống, không ghi đè giá trị đã lưu
    suggestedStartDate: string | null;
    suggestedMonths: number | null;
    save: FinanceSaveFn;
}