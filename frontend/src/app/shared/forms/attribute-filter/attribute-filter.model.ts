import { AttributeDataType } from "@api/models";
import { YesNoLabel } from "@core/i18n/labels.vi";

// Toán tử lọc thuộc tính động - khớp AttributeFilterOperator của backend
export enum AttributeFilterOperator {
    EQ = 'EQ',
    CONTAINS = 'CONTAINS',
}

export const ATTRIBUTE_FILTER_OPERATOR_LABELS: Record<AttributeFilterOperator, string> = {
    [AttributeFilterOperator.EQ]: 'Bằng',
    [AttributeFilterOperator.CONTAINS]: 'Chứa',
};

// Một điều kiện đã đủ mã + giá trị
export interface AttributeCriterion {
    code: string;
    operator: AttributeFilterOperator;
    value: string;
}

// BOOLEAN lọc theo chuỗi 'true' / 'false' như backend
export const BOOLEAN_FILTER_VALUES = [
    { value: String(true), label: YesNoLabel.YES },
    { value: String(false), label: YesNoLabel.NO },
];

const SEPARATOR = ':';

// CONTAINS chỉ cho TEXT
export function operatorsFor(dataType: AttributeDataType | undefined): AttributeFilterOperator[] {
    return dataType === AttributeDataType.TEXT
        ? [AttributeFilterOperator.EQ, AttributeFilterOperator.CONTAINS]
        : [AttributeFilterOperator.EQ];
}

// <mã>:<TOÁN_TỬ>:<giá trị> - giá trị được chứa ':'
export function toAttrParams(criteria: readonly AttributeCriterion[]): string[] {
    return criteria.map(({ code, operator, value }) => [code, operator, value].join(SEPARATOR));
}

// Bỏ qua tham số sai cú pháp (link cũ, sửa tay URL)
export function readAttrParams(values: readonly string[]): AttributeCriterion[] {
    const result: AttributeCriterion[] = [];
    for (const raw of values) {
        const first = raw.indexOf(SEPARATOR);
        const second = first < 0 ? -1 : raw.indexOf(SEPARATOR, first + 1);
        if (second < 0) {
            continue;
        }
        const code = raw.slice(0, first);
        const operator = Object.values(AttributeFilterOperator).find((item) => item === raw.slice(first + 1, second));
        const value = raw.slice(second + 1);
        if (code && operator && value) {
            result.push({ code, operator, value });
        }
    }
    return result;
}

// Nhãn của bộ lọc thuộc tính
export enum AttributeFilterLabel {
    ATTRIBUTE = 'Thuộc tính',
    OPERATOR = 'Điều kiện',
    VALUE = 'Giá trị',
    ADD = 'Thêm điều kiện thuộc tính',
    REMOVE = 'Bỏ điều kiện',
}