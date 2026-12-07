import { ChangeDetectionStrategy, Component, computed, inject, signal } from "@angular/core";
import { AbstractControl, FormArray, NonNullableFormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { MatButton } from "@angular/material/button";
import { MatCheckbox } from "@angular/material/checkbox";
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from "@angular/material/dialog";
import { MatError, MatFormField, MatHint, MatLabel } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { MatProgressSpinner } from "@angular/material/progress-spinner";
import { MatOption, MatSelect } from "@angular/material/select";
import { BlockerList } from "@shared/ui/blocker-list/blocker-list";
import { AttributeOptionEditor } from "../attibute-option-editor/attribute-option-editor";
import { AssetTypeDetailStore } from "../../data/asset-type-detail.store";
import { ToastService } from "@shared/ui/toast/toast.service";
import { AttributeDefinitionDialogData, createOptionGroup, OptionErrorKey, OptionFormGroup, selectRequiresOption, uniqueOptionCodes } from "../attibute-option-editor/attribute-option-form";
import { AttributeDataType, AttributeDefinitionResponse, AttributeOptionResponse, AttributeOptionUsageResponse, AttributeUsageResponse, ErrorCode, FieldErrorDetail, UpdateAttributeDefinitionRequest } from "@api/models";
import { ATTRIBUTE_DATA_TYPE_LABELS, ATTRIBUTE_HOLDER_KIND_LABELS } from "@core/i18n/labels.vi";
import { ATTRIBUTE_CODE_MAX_LENGTH, ATTRIBUTE_CODE_PATTERN, AttributeFormField, CatalogFormErrorKey, MEASURE_UNIT_MAX_LENGTH, NON_NEGATIVE_INTEGER_PATTERN, OPTION_FIELD_PATTERN, optionalText } from "../../data/catalog-ui";
import { CatalogMessage, typeChangeBlockedReason } from "../../catalog-messages";
import { ERROR_MESSAGES_VI } from "@core/i18n/error-messages.vi";
import { NAME_MAX_LENGTH } from "@shared/forms/code-format";
import { takeUntilDestroyed, toSignal } from "@angular/core/rxjs-interop";
import { BlockerGroup } from "@shared/ui/blocker-list/blocker-group.model";
import { finalize, Observable } from "rxjs";
import { suggestAttributeCode } from "../../data/attribute-code";
import { parseHttpError } from "@core/http/parse-http-error";
import { describeHttpError } from "@core/http/http-error-message";

// Khóa nhóm mẫu trong blocker-list
const HOLDERS_GROUP_KEY = 'holders';

// Một hộp thoại cho thêm lẫn sửa. Khi sửa: gọi usage để biết đổi kiểu / bỏ lựa chọn được không
@Component({
    selector: 'app-attribute-definition-dialog',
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
        MatSelect,
        MatOption,
        MatCheckbox,
        MatButton,
        MatProgressSpinner,
        BlockerList,
        AttributeOptionEditor,
    ],
    templateUrl: './attribute-definition-dialog.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AttributeDefinitionDialog {

    private readonly store = inject(AssetTypeDetailStore);
    private readonly toast = inject(ToastService);
    private readonly dialogRef = inject<MatDialogRef<AttributeDefinitionDialog, boolean>>(MatDialogRef);
    private readonly data = inject<AttributeDefinitionDialogData>(MAT_DIALOG_DATA);

    protected readonly definition: AttributeDefinitionResponse | undefined = this.data.definition;
    protected readonly isCreate = !this.definition;
    protected readonly DataType = AttributeDataType;
    protected readonly dataTypes = Object.values(AttributeDataType);
    protected readonly dataTypeLabels = ATTRIBUTE_DATA_TYPE_LABELS;
    protected readonly errorKey = CatalogFormErrorKey;
    protected readonly optionErrorKey = OptionErrorKey;
    protected readonly message = CatalogMessage;
    protected readonly codeDuplicateMessage = ERROR_MESSAGES_VI[ErrorCode.ATTRIBUTE_CODE_DUPLICATE];
    protected readonly codeMaxLength = ATTRIBUTE_CODE_MAX_LENGTH;
    protected readonly labelMaxLength = NAME_MAX_LENGTH;
    protected readonly measureUnitMaxLength = MEASURE_UNIT_MAX_LENGTH;
    protected readonly usage = signal<AttributeUsageResponse | null>(null);
    protected readonly usageLoading = signal(false);
    protected readonly alert = signal<string | null>(null);
    protected readonly submitting = signal(false);
    // Lựa chọn đã lưu bị bỏ trong phiên sửa - trả lại nếu server báo đang dùng
    private removedOptions: AttributeOptionResponse[] = [];

    private readonly fb = inject(NonNullableFormBuilder);
    protected readonly form = this.fb.group({
        code: ['', [Validators.required, Validators.maxLength(ATTRIBUTE_CODE_MAX_LENGTH), Validators.pattern(ATTRIBUTE_CODE_PATTERN)]],
        label: [this.definition?.label ?? '', [Validators.required, Validators.maxLength(NAME_MAX_LENGTH)]],
        dataType: [this.definition?.dataType ?? AttributeDataType.TEXT, Validators.required],
        required: [this.definition?.required ?? false],
        measureUnit: [this.definition?.measureUnit ?? '', Validators.maxLength(MEASURE_UNIT_MAX_LENGTH)],
        deadlineTracked: [this.definition?.deadlineTracked ?? false],
        displayOrder: this.fb.control<number | null>(this.definition?.displayOrder ?? this.data.nextDisplayOrder,
            [Validators.required, Validators.min(0), Validators.pattern(NON_NEGATIVE_INTEGER_PATTERN)]
        ),
        options: new FormArray<OptionFormGroup>(
            this.savedOptions().map((option) => createOptionGroup(option, true)), uniqueOptionCodes
        ),
    }, { validators: selectRequiresOption });

    protected readonly dataType = toSignal(this.form.controls.dataType.valueChanges,
        { initialValue: this.form.controls.dataType.value }
    );
    private readonly requiredValue = toSignal(this.form.controls.required.valueChanges,
        { initialValue: this.form.controls.required.value }
    );

    protected readonly optionUsage = computed(() => new Map<string, AttributeOptionUsageResponse>(
        (this.usage()?.options ?? []).map((option) => [option.code, option])
    ));
    protected readonly typeLockReason = computed(() => {
        const usage = this.usage();
        return usage && !usage.dataTypeChangeable ? typeChangeBlockedReason(usage.valueCount) : null;
    });

    // Mẫu tài sản / lô đang mang giá trị - mục đã thanh lý gắn nhãn riêng
    protected readonly blockerGroups = computed<BlockerGroup[]>(() => {
        const usage = this.usage();
        if (!usage || usage.dataTypeChangeable) {
            return [];
        }
        return [{
            key: HOLDERS_GROUP_KEY,
            label: CatalogMessage.HOLDERS_GROUP_LABEL,
            total: usage.valueCount,
            items: usage.samples.map((holder) => ({
                key: `${holder.kind}-${holder.code}`,
                primary: holder.code,
                secondary: `${holder.name} · ${ATTRIBUTE_HOLDER_KIND_LABELS[holder.kind]}`,
                inactive: holder.disposed,
            })),
        }];
    });

    // Bật "bắt buộc" cho loại đã có tài sản: nhắc tài sản cũ được kiểm ở lần sửa kế tiếp
    protected readonly showRequiredHint = computed(() =>
        this.data.typeHasUsage && this.requiredValue() && !this.definition?.required);

    constructor() {
        if (this.definition) {
            // Mã bất biến - gửi code khi sửa -> 400 UNKNOWN_FIELD
            this.form.controls.code.disable();
            this.loadUsage();
        }
        this.form.controls.dataType.valueChanges
            .pipe(takeUntilDestroyed())
            .subscribe((type) => this.onDataTypeChanged(type));
    }

    // Gợi ý mã từ nhãn khi người dùng chưa tự gõ mã
    protected onLabelInput(): void {
        if (!this.isCreate || this.form.controls.code.dirty) {
            return;
        }
        this.form.controls.code.setValue(suggestAttributeCode(this.form.controls.label.value));
    }

    protected onOptionRemoved(option: AttributeOptionResponse): void {
        this.removedOptions.push(option);
    }

    protected submit(): void {
        if (this.form.invalid || this.submitting() || this.usageLoading()) {
            this.form.markAllAsTouched();
            return;
        }
        this.alert.set(null);
        this.submitting.set(true);
        this.save()
            .pipe(finalize(() => this.submitting.set(false)))
            .subscribe({
                next: () => {
                    this.toast.success(this.isCreate ? CatalogMessage.ATTRIBUTE_CREATED : CatalogMessage.ATTRIBUTE_UPDATED);
                    this.dialogRef.close(true);
                },
                error: (error: unknown) => this.onFailed(error),
            });
    }

    private save(): Observable<AttributeDefinitionResponse> {
        const body = this.buildBody();
        return this.definition
            ? this.store.updateDefinition(this.definition.id, body)
            : this.store.createDefinition({ ...body, code: this.form.controls.code.value });
    }

    // Trường không áp dụng cho kiểu đã chọn không gửi lên - DTO từ chối nếu còn sót
    private buildBody(): UpdateAttributeDefinitionRequest {
        const raw = this.form.getRawValue();
        return {
            label: raw.label.trim(),
            dataType: raw.dataType,
            required: raw.required,
            measureUnit: raw.dataType === AttributeDataType.NUMBER ? optionalText(raw.measureUnit) : undefined,
            options: raw.dataType === AttributeDataType.SELECT
                ? raw.options.map(({ code, label }) => ({ code, label: label.trim() }))
                : undefined,
            deadlineTracked: raw.dataType === AttributeDataType.DATE && raw.deadlineTracked,
            displayOrder: Number(raw.displayOrder),
        };
    }

    // Khóa ô kiểu trong lúc tải - lệnh PUT vẫn kiểm lại dưới khóa
    private loadUsage(): void {
        const definition = this.definition;
        if (!definition) {
            return;
        }
        this.usageLoading.set(true);
        this.form.controls.dataType.disable({ emitEvent: false });
        this.store.usage(definition.id)
            .pipe(finalize(() => this.usageLoading.set(false)))
            .subscribe({
                next: (usage) => this.applyUsage(definition, usage),
                error: () => this.form.controls.dataType.enable({ emitEvent: false }),
            });
    }

    // dataTypeChangeable do server tính (cùng hàm lệnh PUT) - không tự suy từ valueCount
    private applyUsage(definition: AttributeDefinitionResponse, usage: AttributeUsageResponse): void {
        this.usage.set(usage);
        const control = this.form.controls.dataType;
        if (usage.dataTypeChangeable) {
            control.enable({ emitEvent: false });
        } else {
            if (control.value !== definition.dataType) {
                control.setValue(definition.dataType);
            }
            control.disable({ emitEvent: false });
        }
        this.restoreBlockedOptions(usage);
    }

    // Trả lại lựa chọn đã bỏ mà server báo đang dùng
    private restoreBlockedOptions(usage: AttributeUsageResponse): void {
        const blocked = this.removedOptions.filter((option) =>
            usage.options.some((item) => item.code === option.code && !item.removable));
        blocked.forEach((option) => this.form.controls.options.push(createOptionGroup(option, true)));
        this.removedOptions = this.removedOptions.filter((option) => !blocked.includes(option));
    }

    // Đổi kiểu thì xóa giá trị các ô không còn áp dụng
    private onDataTypeChanged(type: AttributeDataType): void {
        const { measureUnit, deadlineTracked, options } = this.form.controls;
        if (type !== AttributeDataType.NUMBER) {
            measureUnit.setValue('');
        }
        if (type !== AttributeDataType.DATE) {
            deadlineTracked.setValue(false);
        }
        if (type !== AttributeDataType.SELECT) {
            options.clear();
            return;
        }
        if (options.length === 0) {
            // Quay lại kiểu SELECT ban đầu: khôi phục lựa chọn đã lưu
            const saved = this.savedOptions();
            const groups = saved.length > 0 ? saved.map((option) => createOptionGroup(option, true)) : [createOptionGroup()];
            groups.forEach((group) => options.push(group));
            this.removedOptions = [];
        }
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        switch (code) {
            case ErrorCode.ATTRIBUTE_CODE_DUPLICATE:
                this.form.controls.code.setErrors({ [CatalogFormErrorKey.DUPLICATE]: true });
                return;
            case ErrorCode.ATTRIBUTE_TYPE_CHANGE_BLOCKED:
            case ErrorCode.ATTRIBUTE_OPTION_IN_USE:
                // Vừa có tài sản mang giá trị: hiện lý do tại chỗ, nạp lại usage để khóa ô / nút
                this.alert.set(ERROR_MESSAGES_VI[code]);
                this.loadUsage();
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

    // fieldErrors -> ô; options[i].code / options[i].label -> ô của lựa chọn; @AssertTrue -> ô tương ứng
    private applyFieldErrors(fieldErrors: FieldErrorDetail[]): void {
        const { code, label, dataType, measureUnit, displayOrder, options } = this.form.controls;
        const controls: Partial<Record<AttributeFormField, AbstractControl>> = {
            [AttributeFormField.CODE]: code,
            [AttributeFormField.LABEL]: label,
            [AttributeFormField.DATA_TYPE]: dataType,
            [AttributeFormField.MEASURE_UNIT]: measureUnit,
            [AttributeFormField.MEASURE_UNIT_VALID]: measureUnit,
            [AttributeFormField.DISPLAY_ORDER]: displayOrder,
            [AttributeFormField.OPTIONS]: options,
            [AttributeFormField.OPTIONS_VALID]: options,
            [AttributeFormField.OPTION_CODES_UNIQUE]: options,
        };
        for (const { field } of fieldErrors) {
            const optionMatch = OPTION_FIELD_PATTERN.exec(field);
            if (optionMatch) {
                options.at(Number(optionMatch[1]))?.get(optionMatch[2])?.setErrors({ [CatalogFormErrorKey.SERVER]: true });
                continue;
            }
            if (field === AttributeFormField.DEADLINE_TRACKED_VALID) {
                this.alert.set(ERROR_MESSAGES_VI[ErrorCode.VALIDATION_FAILED]);
                continue;
            }
            controls[field as AttributeFormField]?.setErrors({ [CatalogFormErrorKey.SERVER]: true });
        }
        this.form.markAllAsTouched();
    }

    // Lựa chọn đã lưu của định nghĩa (chỉ khi đang là SELECT)
    private savedOptions(): AttributeOptionResponse[] {
        return this.definition?.dataType === AttributeDataType.SELECT ? this.definition.options : [];
    }
}