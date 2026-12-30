// Tiền VND nguyên đồng - một chỗ định dạng cho bảng, tab, hộp thoại, gợi ý dưới ô nhập
const MONEY_LOCALE = 'vi-VN';
const MONEY_CURRENCY = 'VND';
const MONEY_FORMAT = new Intl.NumberFormat(MONEY_LOCALE, {
    style: 'currency',
    currency: MONEY_CURRENCY,
    maximumFractionDigits: 0,
});

export const CURRENCY_SYMBOL = '₫';

// 24000000 -> "24.000.000 ₫"; null / undefined -> '' (nơi gọi tự quyết "Chưa ghi nhận")
export function formatMoney(value: number | null | undefined): string {
    return value === null || value === undefined || Number.isNaN(value) ? '' : MONEY_FORMAT.format(value);
}