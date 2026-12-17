import { AbstractControl } from "@angular/forms";
import { FieldErrorDetail } from "@api/models";
import { ATTRIBUTE_FIELD_PREFIX } from "./dynamic-attribute-form/attribute-form.utils";

// Khóa lỗi mặc định khi server từ chối một trường
export enum FieldErrorKey {
    SERVER = 'server',
}

// "options[0].code" -> "options.0.code" (đường dẫn của AbstractControl.get)
const INDEX_PATTERN = /\[(\d+)\]/g;

// Gắn lỗi server vào control theo field; bỏ qua "attributes.*" (applyAttributeFieldErrors lo).
// aliases: trường @AssertTrue không trùng tên control
export function applyFieldErrors(
    form: AbstractControl,
    fieldErrors: readonly FieldErrorDetail[],
    aliases: Readonly<Record<string, AbstractControl>> = {},
    errorKey: string = FieldErrorKey.SERVER,
): void {
    for (const { field } of fieldErrors) {
        if (field.startsWith(ATTRIBUTE_FIELD_PREFIX)) {
            continue;
        }
        const control = aliases[field] ?? form.get(field.replace(INDEX_PATTERN, '.$1'));
        control?.setErrors({ [errorKey]: true });
    }
    form.markAllAsTouched();
}