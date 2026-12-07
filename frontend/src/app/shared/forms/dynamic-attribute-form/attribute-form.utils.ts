import { AbstractControl, FormControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from "@angular/forms";
import { AttributeDataType, AttributeDefinitionResponse, FieldErrorDetail } from "@api/models";
import { AttributeValue, AttributeValues } from "./attribute-values.model";

// Khớp CatalogFieldFormat.TEXT_VALUE_MAX_LENGTH của backend
export const ATTRIBUTE_TEXT_MAX_LENGTH = 500;

// fieldErrors của phần 2 (nhập / sửa tài sản) có dạng "attributes.<mã>"
const ATTRIBUTE_FIELD_PREFIX = 'attributes.';

// Khóa lỗi trên control thuộc tính
export enum AttributeErrorKey {
    NUMBER = 'number',
    MAX_LENGTH = 'maxlength',
    SERVER = 'server',
}

// Sắp theo (displayOrder, id) - khớp thứ tự server
export function sortDefinitions(definitions: AttributeDefinitionResponse[]): AttributeDefinitionResponse[] {
    return [...definitions].sort((a, b) => a.displayOrder - b.displayOrder || compareText(a.id, b.id));
}

// So chuỗi thuần (không theo locale) - UUIDv7 dạng chữ thường
function compareText(a: string, b: string): number {
    if (a === b) {
        return 0;
    }
    return a < b ? -1 : 1;
}

// Ô số: input type=number trả null khi gõ sai, nên chỉ cần chặn NaN / Infinity
const finiteNumber: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
    const value = control.value;
    return value === null || value === '' || Number.isFinite(value) ? null : { [AttributeErrorKey.NUMBER]: true };
};

export function createAttributeControl(
    definition: AttributeDefinitionResponse,
    value: AttributeValue | undefined,
    disabled: boolean,
): FormControl<AttributeValue | null> {
    const validators: ValidatorFn[] = [];
    if (definition.required) {
        validators.push(Validators.required);
    }
    if (definition.dataType === AttributeDataType.NUMBER) {
        validators.push(finiteNumber);
    }
    if (definition.dataType === AttributeDataType.TEXT) {
        validators.push(Validators.maxLength(ATTRIBUTE_TEXT_MAX_LENGTH));
    }
    // Sửa lỗi: trước đây dựng validators nhưng không truyền vào control
    return new FormControl<AttributeValue | null>({ value: value ?? null, disabled }, validators);
}

// Bỏ khóa trống: thiếu khóa = "chưa nhập"; backend trộn với khóa của thuộc tính ngừng dùng
export function buildAttributesPayload(group: FormGroup): AttributeValues {
    const payload: AttributeValues = {};
    Object.entries(group.getRawValue() as Record<string, AttributeValue | null>).forEach(([code, value]) => {
        if (value !== null && value !== '') {
            payload[code] = value;
        }
    });
    return payload;
}

// TODO: Chuẩn bị cho phần 2: gắn fieldErrors "attributes.<mã>" vào đúng control
export function applyAttributeFieldErrors(group: FormGroup, fieldErrors: FieldErrorDetail[]): void {
    fieldErrors
        .filter(({ field }) => field.startsWith(ATTRIBUTE_FIELD_PREFIX))
        .forEach(({ field }) => {
            const control = group.get(field.slice(ATTRIBUTE_FIELD_PREFIX.length));
            control?.setErrors({ [AttributeErrorKey.SERVER]: true });
            control?.markAsTouched();
        });
}