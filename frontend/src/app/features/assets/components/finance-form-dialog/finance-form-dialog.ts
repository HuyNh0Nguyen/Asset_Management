import { ChangeDetectionStrategy, Component, computed, inject, signal } from "@angular/core";
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from "@angular/forms";
import { MatButton } from "@angular/material/button";
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from "@angular/material/dialog";
import { MatError, MatFormField, MatHint, MatLabel, MatSuffix } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { DateField } from "@shared/forms/date-field/date-field";
import { FinanceFormDialogData, FinanceFormResult } from "./finance-form-dialog.model";
import { ToastService } from "@shared/ui/toast/toast.service";
import { costLabelOf, FinanceFieldLabel, FinanceKind } from "../../data/finance-ui";
import { DEPRECIATION_MONTHS_MAX, DEPRECIATION_MONTHS_MIN, INVOICE_NUMBER_MAX_LENGTH, MONEY_MAX, UNIT_COST_MAX } from "@shared/forms/finance-format";
import { CURRENCY_SYMBOL, formatMoney } from "@shared/text/money";
import { FinanceMessage } from "../../finance-messages";
import { describeFieldError, integerValue } from "../../data/asset-ui";
import { toSignal } from "@angular/core/rxjs-interop";
import { applyFieldErrors, FieldErrorKey } from "@shared/forms/field-errors";
import { finalize } from "rxjs";
import { parseHttpError } from "@core/http/parse-http-error";
import { ErrorCode } from "@api/models";
import { describeHttpError } from "@core/http/http-error-message";

// Ghi nhận / sửa nhóm [TC] của tài sản hoặc lô: tiền bắt buộc, ba ô còn lại để trống được
@Component({
    selector: 'app-finance-form-dialog',
    imports: [
        ReactiveFormsModule,
        MatDialogTitle,
        MatDialogContent,
        MatDialogActions,
        MatDialogClose,
        MatFormField,
        MatLabel,
        MatHint,
        MatError,
        MatSuffix,
        MatInput,
        MatButton,
        DateField,
    ],
    templateUrl: './finance-form-dialog.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FinanceFormDialog {

    private readonly data = inject<FinanceFormDialogData>(MAT_DIALOG_DATA);
    private readonly dialogRef = inject<MatDialogRef<FinanceFormDialog, FinanceFormResult>>(MatDialogRef);
    private readonly toast = inject(ToastService);
    private readonly initial = this.data.summary;

    protected readonly isCreate = this.initial.cost === null;
    protected readonly costLabel = costLabelOf(this.data.kind);
    protected readonly costMax = this.data.kind === FinanceKind.BATCH ? UNIT_COST_MAX : MONEY_MAX;
    protected readonly currency = CURRENCY_SYMBOL;
    protected readonly label = FinanceFieldLabel;
    protected readonly text = FinanceMessage;
    protected readonly monthsMin = DEPRECIATION_MONTHS_MIN;
    protected readonly monthsMax = DEPRECIATION_MONTHS_MAX;
    protected readonly invoiceMaxLength = INVOICE_NUMBER_MAX_LENGTH;
    // Gợi ý chỉ điền vào ô đang trống
    protected readonly startHint = this.initial.depreciationStartDate === null && this.data.suggestedStartDate !== null
        ? FinanceMessage.START_HINT_BATCH : '';
    protected readonly monthsHint = this.initial.depreciationMonths === null && this.data.suggestedMonths !== null
        ? FinanceMessage.MONTHS_HINT : '';
    protected readonly submitting = signal(false);

    protected readonly form = new FormGroup({
        cost: new FormControl<number | null>(this.initial.cost,
            [Validators.required, integerValue, Validators.min(0), Validators.max(this.costMax)]),
        depreciationStartDate: new FormControl<string | null>(
            this.initial.depreciationStartDate ?? this.data.suggestedStartDate),
        depreciationMonths: new FormControl<number | null>(this.initial.depreciationMonths ?? this.data.suggestedMonths,
            [integerValue, Validators.min(DEPRECIATION_MONTHS_MIN), Validators.max(DEPRECIATION_MONTHS_MAX)]),
        invoiceNumber: new FormControl(this.initial.invoiceNumber ?? '',
            { nonNullable: true, validators: [Validators.maxLength(INVOICE_NUMBER_MAX_LENGTH)] }),
    });

    // Gợi ý định dạng tiền ngay dưới ô nhập
    private readonly costValue = toSignal(this.form.controls.cost.valueChanges,
        { initialValue: this.form.controls.cost.value }
    );
    protected readonly costHint = computed(() => formatMoney(this.costValue()));

    protected costError(): string {
        const errors = this.form.controls.cost.errors;
        // Trần hiện dạng tiền cho dễ đọc
        return errors?.['max']
            ? `${this.costLabel} tối đa ${formatMoney(this.costMax)}`
            : describeFieldError(errors, this.costLabel);
    }

    protected monthsError(): string {
        return describeFieldError(this.form.controls.depreciationMonths.errors, FinanceFieldLabel.MONTHS);
    }

    protected invoiceError(): string {
        return describeFieldError(this.form.controls.invoiceNumber.errors, FinanceFieldLabel.INVOICE);
    }

    // date-field tự báo ngày gõ sai; ở đây chỉ lỗi server
    protected startError(): string {
        return this.form.controls.depreciationStartDate.hasError(FieldErrorKey.SERVER) ? FinanceMessage.START_INVALID : '';
    }

    protected submit(): void {
        if (this.form.invalid || this.submitting()) {
            this.form.markAllAsTouched();
            return;
        }
        const { cost, depreciationStartDate, depreciationMonths, invoiceNumber } = this.form.getRawValue();
        if (cost === null) {
            return;
        }
        this.submitting.set(true);
        this.data.save(this.data.targetId, {
            cost,
            depreciationStartDate,
            depreciationMonths,
            invoiceNumber: invoiceNumber.trim() || null,
        })
            .pipe(finalize(() => this.submitting.set(false)))
            .subscribe({
                next: () => {
                    this.toast.success(FinanceMessage.SAVED);
                    this.dialogRef.close(FinanceFormResult.SAVED);
                },
                error: (error: unknown) => this.onFailed(error),
            });
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        const controls = this.form.controls;
        switch (code) {
            case ErrorCode.VALIDATION_FAILED:
                // Server gọi ô tiền là originalCost / unitCost
                applyFieldErrors(this.form, fieldErrors, { originaCost: controls.cost, unitCost: controls.cost });
                return;
            case ErrorCode.ASSET_READ_ONLY:
            case ErrorCode.FORBIDDEN:
            case ErrorCode.FIELD_GROUP_FORBIDDEN:
            case ErrorCode.CONFLICT:
                // Trạng thái / quyền vừa đổi - đóng để trang nạp lại, nút biến mất nếu hết quyền
                this.toast.error(describeHttpError(error));
                this.dialogRef.close(FinanceFormResult.STALE);
                return;
            case ErrorCode.RESOURCE_NOT_FOUND:
                this.toast.error(describeHttpError(error));
                this.dialogRef.close(FinanceFormResult.NOT_FOUND);
                return;
            default:
                this.toast.error(describeHttpError(error));
        }
    }
}