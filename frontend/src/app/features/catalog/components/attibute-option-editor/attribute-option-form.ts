import { AbstractControl, FormArray, FormControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from "@angular/forms";
import { AttributeDataType, AttributeDefinitionResponse, AttributeOptionResponse } from "@api/models";
import { AttributeFormField } from "../../data/catalog-ui";
import { CODE_MAX_LENGTH, CODE_PATTERN, NAME_MAX_LENGTH } from "@shared/forms/code-format";

export type OptionFormGroup = FormGroup<{
    code: FormControl<string>;
    label: FormControl<string>;
    // Lựa chọn đã lưu: mã cố định (mã là danh tính của lựa chọn)
    persisted: FormControl<boolean>;
}>;

export enum OptionErrorKey {
    DUPLICATE_CODES = 'duplicateCodes',
    OPTIONS_REQUIRED = 'optionsRequired',
}

export interface AttributeDefinitionDialogData {
    // Vắng = thêm mới
    definition?: AttributeDefinitionResponse;
    // Gợi ý thứ tự khi thêm: max + 10
    nextDisplayOrder: number;
    // Loại đã có tài sản / lô - nhắc khi bật "bắt buộc"
    typeHasUsage: boolean;
}

// Mã lựa chọn: CodeFormat.PATTERN
export function createOptionGroup(option?: AttributeOptionResponse, persisted = false): OptionFormGroup {
    const group: OptionFormGroup = new FormGroup({
        code: new FormControl(option?.code ?? '', {
            nonNullable: true,
            validators: [Validators.required, Validators.maxLength(CODE_MAX_LENGTH), Validators.pattern(CODE_PATTERN)],
        }),
        label: new FormControl(option?.label ?? '', {
            nonNullable: true,
            validators: [Validators.required, Validators.maxLength(NAME_MAX_LENGTH)],
        }),
        persisted: new FormControl(persisted, { nonNullable: true }),
    });
    if (persisted) {
        group.controls.code.disable();
    }
    return group;
}

// Báo trùng mã ngay trên client (server vẫn kiểm optionCodesUnique)
export const uniqueOptionCodes: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
    const codes = (control as FormArray<OptionFormGroup>).getRawValue()
        .map((option) => option.code)
        .filter((code) => code !== '');
    return new Set(codes).size === codes.length ? null : { [OptionErrorKey.DUPLICATE_CODES]: true };
};

// Validator cấp form: kiểu SELECT cần ít nhất một lựa chọn
export const selectRequiresOption: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
    const dataType = control.get(AttributeFormField.DATA_TYPE)?.value;
    const options = control.get(AttributeFormField.OPTIONS) as FormArray | null;
    return dataType === AttributeDataType.SELECT && (options?.length ?? 0) === 0
        ? { [OptionErrorKey.OPTIONS_REQUIRED]: true }
        : null;
};