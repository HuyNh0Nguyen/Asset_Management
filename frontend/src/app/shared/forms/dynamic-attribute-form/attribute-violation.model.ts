// Lý do vi phạm thuộc tính - khớp AttributeViolationReason của backend (fieldErrors[].message)
export enum AttributeViolationReason {
    UNKNOWN_ATTRIBUTE = 'UNKNOWN_ATTRIBUTE',
    INACTIVE_ATTRIBUTE = 'INACTIVE_ATTRIBUTE',
    REQUIRED = 'REQUIRED',
    TYPE_MISMATCH = 'TYPE_MISMATCH',
    TOO_LONG = 'TOO_LONG',
    INVALID_DATE = 'INVALID_DATE',
    UNKNOWN_OPTION = 'UNKNOWN_OPTION',
}

const ATTRIBUTE_VIOLATION_MESSAGES: Record<AttributeViolationReason, string> = {
    [AttributeViolationReason.UNKNOWN_ATTRIBUTE]: 'Thuộc tính không còn tồn tại',
    [AttributeViolationReason.INACTIVE_ATTRIBUTE]: 'Thuộc tính đã ngừng dùng',
    [AttributeViolationReason.REQUIRED]: 'Bắt buộc nhập',
    [AttributeViolationReason.TYPE_MISMATCH]: 'Giá trị sai kiểu dữ liệu',
    [AttributeViolationReason.TOO_LONG]: 'Giá trị quá dài',
    [AttributeViolationReason.INVALID_DATE]: 'Ngày không hợp lệ',
    [AttributeViolationReason.UNKNOWN_OPTION]: 'Lựa chọn không còn tồn tại',
};

const FALLBACK_MESSAGE = 'Giá trị không hợp lệ';

// Định nghĩa vừa đổi trong lúc form đang mở - bên gọi nạp lại định nghĩa
const DEFINITION_CHANGED_REASONS: ReadonlySet<string> = new Set([
    AttributeViolationReason.UNKNOWN_ATTRIBUTE,
    AttributeViolationReason.INACTIVE_ATTRIBUTE,
    AttributeViolationReason.UNKNOWN_OPTION,
]);

// matched = form có control cho mã này
export interface AttributeViolation {
    code: string;
    reason: string;
    matched: boolean;
}

// FE không hiển thị message của server như một câu - tra theo mã lý do
export function attributeViolationMessage(reason: unknown): string {
    return typeof reason === 'string' && reason in ATTRIBUTE_VIOLATION_MESSAGES
        ? ATTRIBUTE_VIOLATION_MESSAGES[reason as AttributeViolationReason]
        : FALLBACK_MESSAGE;
}

// Thiếu control (VD thuộc tính bắt buộc mới thêm) cũng nghĩa là định nghĩa đã đổi
export function hasDefinitionChange(violations: readonly AttributeViolation[]): boolean {
    return violations.some((violation) => !violation.matched || DEFINITION_CHANGED_REASONS.has(violation.reason));
}