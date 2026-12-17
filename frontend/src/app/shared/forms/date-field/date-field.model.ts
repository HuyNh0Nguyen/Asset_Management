// Giá trị trao đổi với form / server: 'YYYY-MM-DD' (LocalDate) - không giờ, không lệch múi giờ
const ISO_DATE_PATTERN = /^(\d{4})-(\d{2})-(\d{2})$/;

export const DATE_LOCALE = 'vi-VN';
// Điện thoại: lịch mở dạng hộp thoại
export const DATE_FIELD_PHONE_QUERY = '(max-width:599.98px)';

export enum DateFieldText {
    PLACEHOLDER = 'dd/mm/yyyy',
    TODAY = 'Hôm nay',
    CLEAR = 'Xóa ngày',
    PICK_YEAR = 'Chọn năm',
    INVALID = 'Ngày không hợp lệ (dd/mm/yyyy)',
    MIN = 'Không được trước ngày',
    MAX = 'Không được sau ngày',
}

// Khóa lỗi date-field báo lên control cha
export enum DateFieldErrorKey {
    INVALID = 'dateInvalid',
    MIN = 'dateMin',
    MAX = 'dateMax',
}

// Khóa lỗi MatDatepickerInput gắn vào ô bên trong
export enum DatepickerErrorKey {
    PARSE = 'matDatepickerParse',
    MIN = 'matDatepickerMin',
    MAX = 'matDatepickerMax',
}

// Ngày theo giờ máy; null nếu ngày không có thật (31/02...)
export function createLocalDate(year: number, monthIndex: number, day: number): Date | null {
    const date = new Date(2000, 0, 1);
    // setFullYear: năm 0-99 không bị hiểu thành 19xx
    date.setFullYear(year, monthIndex, day);
    const exists = date.getFullYear() === year && date.getMonth() === monthIndex && date.getDate() === day;
    return exists ? date : null;
}

export function isoToDate(value: string | null | undefined): Date | null {
    const match = value ? ISO_DATE_PATTERN.exec(value) : null;
    return match ? createLocalDate(Number(match[1]), Number(match[2]) - 1, Number(match[3])) : null;
}

export function dateToIso(date: Date | null | undefined): string | null {
    if (!date || Number.isNaN(date.getTime())) {
        return null;
    }
    const year = String(date.getFullYear()).padStart(4, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}