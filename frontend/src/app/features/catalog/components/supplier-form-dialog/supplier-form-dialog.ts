import { ChangeDetectionStrategy, Component, inject, signal } from "@angular/core";
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { MatButton } from "@angular/material/button";
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from "@angular/material/dialog";
import { MatError, MatFormField, MatHint, MatLabel } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { SuppliersStore } from "../../data/suppliers.store";
import { ToastService } from "@shared/ui/toast/toast.service";
import { SupplierFormDialogData } from "./supplier-form-dialog.model";
import { CatalogMessage } from "../../catalog-messages";
import { CatalogFormErrorKey, optionalText, SupplierFormField, TAX_CODE_PATTERN } from "../../data/catalog-ui";
import { CODE_MAX_LENGTH, CODE_PATTERN, DESCRIPTION_MAX_LENGTH, EMAIL_MAX_LENGTH, NAME_MAX_LENGTH, PHONE_PATTERN } from "@shared/forms/code-format";
import { finalize, Observable } from "rxjs";
import { ErrorCode, FieldErrorDetail, SupplierResponse } from "@api/models";
import { parseHttpError } from "@core/http/parse-http-error";
import { describeHttpError } from "@core/http/http-error-message";

// Thêm: mã + thông tin. Sửa: mã chỉ đọc (bất biến)
@Component({
    selector: 'app-supplier-form-dialog',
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
        MatInput,
        MatButton,
    ],
    templateUrl: './supplier-form-dialog.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SupplierFormDialog {

    private readonly store = inject(SuppliersStore);
    private readonly toast = inject(ToastService);
    private readonly dialogRef = inject<MatDialogRef<SupplierFormDialog, boolean>>(MatDialogRef);
    protected readonly supplier = inject<SupplierFormDialogData>(MAT_DIALOG_DATA).supplier;

    protected readonly isCreate = !this.supplier;
    protected readonly codeHint = CatalogMessage.SUPPLIER_CODE_HINT;
    protected readonly errorKey = CatalogFormErrorKey;
    protected readonly codeMaxLength = CODE_MAX_LENGTH;
    protected readonly nameMaxLength = NAME_MAX_LENGTH;
    protected readonly emailMaxLength = EMAIL_MAX_LENGTH;
    protected readonly addressMaxLength = DESCRIPTION_MAX_LENGTH;
    protected readonly submitting = signal(false);

    // Trường tùy chọn: rỗng thì validator pattern / email bỏ qua
    protected readonly form = inject(NonNullableFormBuilder).group({
        code: ['', [Validators.required, Validators.maxLength(CODE_MAX_LENGTH), Validators.pattern(CODE_PATTERN)]],
        name: [this.supplier?.name ?? '', [Validators.required, Validators.maxLength(NAME_MAX_LENGTH)]],
        taxCode: [this.supplier?.taxCode ?? '', Validators.pattern(TAX_CODE_PATTERN)],
        contactName: [this.supplier?.contactName ?? '', Validators.maxLength(NAME_MAX_LENGTH)],
        phoneNumber: [this.supplier?.phoneNumber ?? '', Validators.pattern(PHONE_PATTERN)],
        email: [this.supplier?.email ?? '', [Validators.email, Validators.maxLength(EMAIL_MAX_LENGTH)]],
        address: [this.supplier?.address ?? '', Validators.maxLength(DESCRIPTION_MAX_LENGTH)],
    });

    constructor() {
        // Mã bất biến - gửi code khi sửa -> 400 UNKNOWN_FIELD
        if (!this.isCreate) {
            this.form.controls.code.disable();
        }
    }

    protected upperCaseCode(): void {
        const control = this.form.controls.code;
        const upper = control.value.toUpperCase();
        if (upper !== control.value) {
            control.setValue(upper);
        }
    }

    protected submit(): void {
        if (this.form.invalid || this.submitting()) {
            this.form.markAllAsTouched();
            return;
        }
        this.submitting.set(true);
        this.save()
            .pipe(finalize(() => this.submitting.set(false)))
            .subscribe({
                next: () => {
                    this.toast.success(this.isCreate ? CatalogMessage.SUPPLIER_CREATED : CatalogMessage.SUPPLIER_UPDATED);
                    this.dialogRef.close(true);
                },
                error: (error: unknown) => this.onFailed(error),
            });
    }

    private save(): Observable<SupplierResponse> {
        const raw = this.form.getRawValue();
        const body = {
            name: raw.name.trim(),
            taxCode: optionalText(raw.taxCode),
            contactName: optionalText(raw.contactName),
            phoneNumber: optionalText(raw.phoneNumber),
            email: optionalText(raw.email),
            address: optionalText(raw.address),
        };
        return this.supplier ? this.store.update(this.supplier.id, body) : this.store.create({ ...body, code: raw.code });
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        switch (code) {
            case ErrorCode.SUPPLIER_CODE_DUPLICATE:
                this.form.controls.code.setErrors({ [CatalogFormErrorKey.DUPLICATE]: true });
                return;
            case ErrorCode.VALIDATION_FAILED:
                this.applyFieldErrors(fieldErrors);
                return;
            case ErrorCode.CONFLICT:
            case ErrorCode.RESOURCE_NOT_FOUND:
                this.toast.error(describeHttpError(error));
                this.dialogRef.close(true);
                return;
            default:
                this.toast.error(describeHttpError(error));
        }
    }

    private applyFieldErrors(fieldErrors: FieldErrorDetail[]): void {
        const controls: Record<SupplierFormField, AbstractControl> = {
            [SupplierFormField.CODE]: this.form.controls.code,
            [SupplierFormField.NAME]: this.form.controls.name,
            [SupplierFormField.TAX_CODE]: this.form.controls.taxCode,
            [SupplierFormField.CONTACT_NAME]: this.form.controls.contactName,
            [SupplierFormField.PHONE_NUMBER]: this.form.controls.phoneNumber,
            [SupplierFormField.EMAIL]: this.form.controls.email,
            [SupplierFormField.ADDRESS]: this.form.controls.address,
        };
        for (const { field } of fieldErrors) {
            controls[field as SupplierFormField]?.setErrors({ [CatalogFormErrorKey.SERVER]: true });
        }
        this.form.markAllAsTouched();
    }
}