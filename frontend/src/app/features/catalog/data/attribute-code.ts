import { normalizeSearchText } from "@shared/text/normalize-search-text";
import { ATTRIBUTE_CODE_MAX_LENGTH } from "./catalog-ui";

// Ký tự ngoài [a-z0-9] gộp thành một gạch dưới
const NON_CODE_CHARS = /[^a-z0-9]+/g;
// Mã phải bắt đầu bằng chữ: bỏ số / gạch dưới ở đầu
const LEADING_NON_LETTERS = /^[^a-z]+/;
const TRAILING_UNDERSCORES = /_+$/;

// Gợi ý mã từ nhãn: "Hệ điều hành" -> "he_dieu_hanh", "Đ" -> "d"
export function suggestAttributeCode(label: string): string {
    return normalizeSearchText(label)
        .replace(NON_CODE_CHARS, '_')
        .replace(LEADING_NON_LETTERS, '')
        .slice(0, ATTRIBUTE_CODE_MAX_LENGTH)
        .replace(TRAILING_UNDERSCORES, '');
}