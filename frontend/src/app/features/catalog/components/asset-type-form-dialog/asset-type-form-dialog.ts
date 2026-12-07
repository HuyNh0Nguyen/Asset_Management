import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from "@angular/core";
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { MatButton } from "@angular/material/button";
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from "@angular/material/dialog";
import { MatError, MatFormField, MatHint, MatLabel } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { MatRadioButton, MatRadioGroup } from "@angular/material/radio";
import { AssetTypesStore } from "../../data/asset-types.store";
import { ToastService } from "@shared/ui/toast/toast.service";
import { AssetTypeFormDialogData, AssetTypeFormResult } from "./asset-type-form-dialog.model";
import { AssetTypeAction, AssetTypeResponse, ErrorCode, FieldErrorDetail, TrackingMode } from "@api/models";
import { TRACKING_MODE_LABELS } from "@core/i18n/labels.vi";
import { ASSET_TYPE_CODE_MAX_LENGTH, ASSET_TYPE_CODE_PATTERN, AssetTypeFormField, CatalogFormErrorKey, optionalText, TRACKING_MODE_HINTS } from "../../data/catalog-ui";
import { CatalogMessage, trackingModeLockedReason } from "../../catalog-messages";
import { DESCRIPTION_MAX_LENGTH, NAME_MAX_LENGTH } from "@shared/forms/code-format";
import { finalize, Observable } from "rxjs";
import { parseHttpError } from "@core/http/parse-http-error";
import { ERROR_MESSAGES_VI } from "@core/i18n/error-messages.vi";
import { describeHttpError } from "@core/http/http-error-message";

// Thêm: mã, tên, mô tả, phương thức. Sửa: mã chỉ đọc; phương thức khóa khi đã có tài sản / lô
@Component({
    selector: 'app-asset-type-form-dialog',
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
        MatRadioGroup,
        MatRadioButton,
    ],
    templateUrl: './asset-type-form-dialog.html',
    changeDetection: ChangeDetectionStrategy.OnPush
})
export class AssetTypeFormDialog {

    private readonly store = inject(AssetTypesStore);
    private readonly toast = inject(ToastService);
    private readonly dialogRef = inject<MatDialogRef<AssetTypeFormDialog, AssetTypeFormResult>>(MatDialogRef);
    private readonly initial = inject<AssetTypeFormDialogData>(MAT_DIALOG_DATA).type;

    // Nạp lại sau 422 ASSET_TYPE_TRACKING_MODE_LOCKED
    protected readonly type = signal<AssetTypeResponse | undefined>(this.initial);
    protected readonly isCreate = !this.initial;
    protected readonly trackingModes = Object.values(TrackingMode);
    protected readonly trackingModeLabels = TRACKING_MODE_LABELS;
    protected readonly trackingModeHints = TRACKING_MODE_HINTS;
    protected readonly codeHint = CatalogMessage.ASSET_TYPE_CODE_HINT;
    protected readonly errorKey = CatalogFormErrorKey;
    protected readonly codeMaxLength = ASSET_TYPE_CODE_MAX_LENGTH;
    protected readonly nameMaxLength = NAME_MAX_LENGTH;
    protected readonly descriptionMaxLength = DESCRIPTION_MAX_LENGTH;
    protected readonly submitting = signal(false);
    protected readonly alert = signal<string | null>(null);

    // Quyết định từ allowedActions của server, FE không tự suy từ usage
    protected readonly trackingModeLocked = computed(() => {
        const type = this.type();
        return !!type && !type.allowedActions.includes(AssetTypeAction.CHANGE_TRACKING_MODE);
    });
    protected readonly lockReason = computed(() => {
        const usage = this.type()?.usage;
        return this.trackingModeLocked() && usage ? trackingModeLockedReason(usage) : null;
    });

    protected readonly form = inject(NonNullableFormBuilder).group({
        code: ['', [Validators.required, Validators.maxLength(ASSET_TYPE_CODE_MAX_LENGTH), Validators.pattern(ASSET_TYPE_CODE_PATTERN)]],
        name: [this.initial?.name ?? '', [Validators.required, Validators.maxLength(NAME_MAX_LENGTH)]],
        description: [this.initial?.description ?? '', Validators.maxLength(DESCRIPTION_MAX_LENGTH)],
        trackingMode: [this.initial?.trackingMode ?? TrackingMode.SERIAL, Validators.required],
    });

    constructor() {
        // Mã bất biến - gửi code khi sửa -> 400 UNKNOWN_FIELD
        if (!this.isCreate) {
            this.form.controls.code.disable();
        }
        effect(() => {
            const control = this.form.controls.trackingMode;
            if (this.trackingModeLocked()) {
                control.disable();
            } else {
                control.enable();
            }
        });
    }

    // Tự viết hoa khi gõ; server không tự viết hoa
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
        this.alert.set(null);
        this.submitting.set(true);
        this.save()
            .pipe(finalize(() => this.submitting.set(false)))
            .subscribe({
                next: (saved) => {
                    this.toast.success(this.isCreate ? CatalogMessage.ASSET_TYPE_CREATED : CatalogMessage.ASSET_TYPE_UPDATED);
                    this.dialogRef.close(saved);
                },
                error: (error: unknown) => this.onFailed(error),
            });
    }

    private save(): Observable<AssetTypeResponse> {
        const { code, name, description, trackingMode } = this.form.getRawValue();
        const body = { name: name.trim(), description: optionalText(description), trackingMode };
        const type = this.type();
        return type ? this.store.update(type.id, body) : this.store.create({ ...body, code });
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        switch (code) {
            case ErrorCode.ASSET_TYPE_CODE_DUPLICATE:
                this.form.controls.code.setErrors({ [CatalogFormErrorKey.DUPLICATE]: true });
                return;
            case ErrorCode.ASSET_TYPE_TRACKING_MODE_LOCKED:
                // Vừa có tài sản được nhập: hiện lý do tại chỗ, khóa ô phương thức
                this.alert.set(ERROR_MESSAGES_VI[code]);
                this.reloadType();
                return;
            case ErrorCode.VALIDATION_FAILED:
                this.applyFieldErrors(fieldErrors);
                return;
            case ErrorCode.CONFLICT:
            case ErrorCode.RESOURCE_NOT_FOUND:
                this.toast.error(describeHttpError(error));
                this.dialogRef.close(null);
                return;
            default:
                this.toast.error(describeHttpError(error));
        }
    }

    // Lấy lại allowedActions + usage, trả ô phương thức về giá trị hiện tại
    private reloadType(): void {
        const type = this.type();
        if (!type) {
            return;
        }
        this.store.get(type.id).subscribe({
            next: (fresh) => {
                this.type.set(fresh);
                this.form.controls.trackingMode.setValue(fresh.trackingMode);
            },
            error: () => this.dialogRef.close(null),
        });
    }

    private applyFieldErrors(fieldErrors: FieldErrorDetail[]): void {
        const controls: Record<AssetTypeFormField, AbstractControl> = {
            [AssetTypeFormField.CODE]: this.form.controls.code,
            [AssetTypeFormField.NAME]: this.form.controls.name,
            [AssetTypeFormField.DESCRIPTION]: this.form.controls.description,
            [AssetTypeFormField.TRACKING_MODE]: this.form.controls.trackingMode,
        };
        for (const { field } of fieldErrors) {
            controls[field as AssetTypeFormField]?.setErrors({ [CatalogFormErrorKey.SERVER]: true });
        }
        this.form.markAllAsTouched();
    }
}