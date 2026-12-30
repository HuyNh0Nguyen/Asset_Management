import { ChangeDetectionStrategy, Component, computed, inject, signal } from "@angular/core";
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, Validators } from "@angular/forms";
import { MatButton } from "@angular/material/button";
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from "@angular/material/dialog";
import { MatError, MatFormField, MatHint, MatLabel, MatSuffix } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { AssetTypeFinanceDialogData, AssetTypeFinanceResult } from "./asset-type-finance-dialog.model";
import { ToastService } from "@shared/ui/toast/toast.service";
import { CatalogFinanceMessage } from "../../catalog-finance-messages";
import { CURRENCY_SYMBOL, formatMoney } from "@shared/text/money";
import { DEPRECIATION_MONTHS_MAX, DEPRECIATION_MONTHS_MIN, MONEY_MAX } from "@shared/forms/finance-format";
import { toSignal } from "@angular/core/rxjs-interop";
import { integerValue, NumberErrorKey } from "@shared/forms/number-validators";
import { applyFieldErrors, FieldErrorKey } from "@shared/forms/field-errors";
import { finalize } from "rxjs";
import { parseHttpError } from "@core/http/parse-http-error";
import { ErrorCode } from "@api/models";
import { describeHttpError } from "@core/http/http-error-message";

// Đơn giá tối thiểu khi có khai (CHECK > 0 của V2)
const PRICE_MIN = 1;

// Hai trường [TC] của loại: đều để trống được; đơn giá trống = loại chưa mở đề xuất
@Component({
    selector: 'app-asset-type-finance-dialog',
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
    ],
    templateUrl: './asset-type-finance-dialog.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AssetTypeFinanceDialog {

    private readonly data = inject<AssetTypeFinanceDialogData>(MAT_DIALOG_DATA);
    private readonly dialogRef = inject<MatDialogRef<AssetTypeFinanceDialog, AssetTypeFinanceResult>>(MatDialogRef);
    private readonly toast = inject(ToastService);

    protected readonly type = this.data.type;
    protected readonly text = CatalogFinanceMessage;
    protected readonly currency = CURRENCY_SYMBOL;
    protected readonly priceMin = PRICE_MIN;
    protected readonly monthsMin = DEPRECIATION_MONTHS_MIN;
    protected readonly monthsMax = DEPRECIATION_MONTHS_MAX;
    protected readonly submitting = signal(false);

    protected readonly form = new FormGroup({
        referenceUnitPrice: new FormControl<number | null>(this.type.finance?.referenceUnitPrice ?? null,
            [integerValue, Validators.min(PRICE_MIN), Validators.max(MONEY_MAX)]),
        defaultDepreciationMonths: new FormControl<number | null>(this.type.finance?.defaultDepreciationMonths ?? null,
            [integerValue, Validators.min(DEPRECIATION_MONTHS_MIN), Validators.max(DEPRECIATION_MONTHS_MAX)]),
    });

    private readonly priceValue = toSignal(this.form.controls.referenceUnitPrice.valueChanges,
        { initialValue: this.form.controls.referenceUnitPrice.value });
    // Có số -> định dạng tiền
    protected readonly priceHint = computed(() =>
        formatMoney(this.priceValue()) || CatalogFinanceMessage.PRICE_EMPTY_HINT);

    protected priceError(): string {
        return this.describe(this.form.controls.referenceUnitPrice, CatalogFinanceMessage.PRICE_LABEL,
            formatMoney(PRICE_MIN), formatMoney(MONEY_MAX)
        );
    }

    protected monthsError(): string {
        return this.describe(this.form.controls.defaultDepreciationMonths, CatalogFinanceMessage.MONTHS_LABEL,
            String(DEPRECIATION_MONTHS_MIN), String(DEPRECIATION_MONTHS_MAX)
        );
    }

    protected submit(): void {
        if (this.form.invalid || this.submitting()) {
            this.form.markAllAsTouched();
            return;
        }
        const { referenceUnitPrice, defaultDepreciationMonths } = this.form.getRawValue();
        this.submitting.set(true);
        // undefined = vắng trong JSON -> server lưu NULL (PUT thay trọn hai trường)
        this.data.save(this.type.id, {
            referenceUnitPrice: referenceUnitPrice ?? undefined,
            defaultDepreciationMonths: defaultDepreciationMonths ?? undefined,
        })
            .pipe(finalize(() => this.submitting.set(false)))
            .subscribe({
                next: (saved) => {
                    this.toast.success(CatalogFinanceMessage.SAVED);
                    this.dialogRef.close(saved);
                },
                error: (error: unknown) => this.onFailed(error),
            });
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        switch (code) {
            case ErrorCode.VALIDATION_FAILED:
                applyFieldErrors(this.form, fieldErrors);
                return;
            case ErrorCode.FORBIDDEN:
            case ErrorCode.FIELD_GROUP_FORBIDDEN:
            case ErrorCode.CONFLICT:
            case ErrorCode.RESOURCE_NOT_FOUND:
                // Quyền / dữ liệu vừa đổi - đóng để trang nạp lại
                this.toast.error(describeHttpError(error));
                this.dialogRef.close(null);
                return;
            default:
                this.toast.error(describeHttpError(error));
        }
    }

    private describe(control: AbstractControl, label: string, min: string, max: string): string {
        const errors = control.errors;
        if (!errors) {
            return '';
        }
        if (errors[NumberErrorKey.INTEGER]) {
            return `${label} ${CatalogFinanceMessage.MUST_BE_INTEGER}`;
        }
        if (errors['min']) {
            return `${label} ${CatalogFinanceMessage.MIN_PREFIX} ${min}`;
        }
        if (errors['max']) {
            return `${label} ${CatalogFinanceMessage.MAX_PREFIX} ${max}`;
        }
        return errors[FieldErrorKey.SERVER] ? `${label} ${CatalogFinanceMessage.INVALID}` : '';
    }
}