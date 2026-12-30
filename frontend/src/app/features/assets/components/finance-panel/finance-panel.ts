import { DatePipe } from "@angular/common";
import { ChangeDetectionStrategy, Component, computed, inject, input, output, ViewContainerRef } from "@angular/core";
import { MatButton } from "@angular/material/button";
import { MatDialog } from "@angular/material/dialog";
import { MatIcon } from "@angular/material/icon";
import { costLabelOf, FinanceFieldLabel, FinanceKind, FinanceResponse, incompleteReasonOf, isFullyDepreciated, toFinanceSummary } from "../../data/finance-ui";
import { MoneyPipe } from "@shared/text/money.pipe";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { FinanceFormDialogData, FinanceFormResult, FinanceSaveFn } from "../finance-form-dialog/finance-form-dialog.model";
import { FinanceMessage } from "../../finance-messages";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { DATE_FORMAT } from "../../data/asset-ui";
import { FinanceFormDialog } from "../finance-form-dialog/finance-form-dialog";
import { appDialogConfig, DialogWidth } from "@shared/ui/dialog/app-dialog-config";

// Tab Tài chính (tài sản | lô): ba trạng thái + mở form ghi nhận / sửa.
// Trang chỉ dựng component khi response có khóa finance
@Component({
    selector: 'app-finance-panel',
    imports: [DatePipe, MatButton, MatIcon, MoneyPipe, StatusChip],
    templateUrl: './finance-panel.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FinancePanel {

    private readonly dialog = inject(MatDialog);
    private readonly viewContainerRef = inject(ViewContainerRef);

    readonly kind = input.required<FinanceKind>();
    readonly targetId = input.required<string>();
    readonly finance = input.required<FinanceResponse>();
    // EDIT_FINANCE ∈ allowedActions - FE không tự suy quyền
    readonly canEdit = input(false);
    // Tài sản DISPOSED: khấu hao dừng ở ngày thanh lý
    readonly disposed = input(false);
    readonly suggestedStartDate = input<string | null>(null);
    readonly suggestedMonths = input<number | null>(null);
    readonly save = input.required<FinanceSaveFn>();
    // 422 / 403 / 409: trang nạp lại
    readonly stale = output<void>();
    // 404: trang về danh sách
    readonly missing = output<void>();

    protected readonly summary = computed(() => toFinanceSummary(this.kind(), this.finance()));
    protected readonly costLabel = computed(() => costLabelOf(this.kind()));
    protected readonly isBatch = computed(() => this.kind() === FinanceKind.BATCH);
    protected readonly fullyDepreciated = computed(() => isFullyDepreciated(this.summary()));
    protected readonly incompleteReason = computed(() => incompleteReasonOf(this.summary(), this.disposed()));
    protected readonly note = computed(() => this.disposed() ? FinanceMessage.NOTE_DISPOSED : FinanceMessage.NOTE_TODAY);
    protected readonly label = FinanceFieldLabel;
    protected readonly text = FinanceMessage;
    protected readonly tone = StatusTone;
    protected readonly dateFormat = DATE_FORMAT;

    protected openForm(): void {
        const data: FinanceFormDialogData = {
            kind: this.kind(),
            targetId: this.targetId(),
            summary: this.summary(),
            suggestedStartDate: this.suggestedStartDate(),
            suggestedMonths: this.suggestedMonths(),
            save: this.save(),
        };
        this.dialog.open<FinanceFormDialog, FinanceFormDialogData, FinanceFormResult>(FinanceFormDialog,
            appDialogConfig(data, DialogWidth.MEDIUM, this.viewContainerRef))
            .afterClosed()
            .subscribe((result) => {
                if (result === FinanceFormResult.STALE) {
                    this.stale.emit();
                } else if (result === FinanceFormResult.NOT_FOUND) {
                    this.missing.emit();
                }
            });
    }
}