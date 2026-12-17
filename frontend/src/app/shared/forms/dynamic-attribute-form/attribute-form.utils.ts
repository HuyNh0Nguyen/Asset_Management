import { AbstractControl, FormControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from "@angular/forms";
import { AttributeDataType, AttributeDefinitionResponse, FieldErrorDetail } from "@api/models";
import { AttributeValue, AttributeValues } from "./attribute-values.model";
import { AttributeViolation } from "./attribute-violation.model";
import { YesNoLabel } from "@core/i18n/labels.vi";

// Khớp CatalogFieldFormat.TEXT_VALUE_MAX_LENGTH của backend
export const ATTRIBUTE_TEXT_MAX_LENGTH = 500;

// fieldErrors của nhập / sửa tài sản có dạng "attributes.<mã>"
export const ATTRIBUTE_FIELD_PREFIX = 'attributes.';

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

// Gắn mã lý do vào đúng control; trả về danh sách để bên gọi biết định nghĩa có đổi không
export function applyAttributeFieldErrors(group: FormGroup, fieldErrors: readonly FieldErrorDetail[]): AttributeViolation[] {
    return fieldErrors
        .filter(({ field }) => field.startsWith(ATTRIBUTE_FIELD_PREFIX))
        .map(({ field, message }) => {
            const code = field.slice(ATTRIBUTE_FIELD_PREFIX.length);
            const reason = message ?? '';
            const control = group.get(code);
            control?.setErrors({ [AttributeErrorKey.SERVER]: reason });
            control?.markAsTouched();
            return { code, reason, matched: control !== null };
        });
}

// Bỏ các khóa vừa bị server từ chối - giữ phần còn hợp lệ khi nạp lại định nghĩa
export function withoutAttributes(values: AttributeValues, codes: readonly string[]): AttributeValues {
    const result: AttributeValues = { ...values };
    codes.forEach((code) => delete result[code]);
    return result;
}

// Hiển thị chỉ đọc: SELECT ra nhãn, BOOLEAN ra Có / Không, NUMBER kèm đơn vị
export function formatAttributeValue(definition: AttributeDefinitionResponse, value: AttributeValue): string {
    switch (definition.dataType) {
        case AttributeDataType.SELECT:
            return definition.options.find((option) => option.code === value)?.label ?? String(value);
        case AttributeDataType.BOOLEAN:
            return value ? YesNoLabel.YES : YesNoLabel.NO;
        case AttributeDataType.NUMBER:
            return definition.measureUnit ? `${value} ${definition.measureUnit}` : String(value);
        default:
            return String(value);
    }
}