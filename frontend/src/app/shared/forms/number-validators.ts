import { ValidatorFn } from "@angular/forms";

// Khóa lỗi của validator số dùng chung
export enum NumberErrorKey {
    INTEGER = 'integer',
}

// Rỗng để required lo; số lẻ -> lỗi (tiền VND, số tháng đều là số nguyên)
export const integerValue: ValidatorFn = (control) => {
    const value = control.value;
    return value === null || value === '' || Number.isInteger(value) ? null : { [NumberErrorKey.INTEGER]: true };
}