import { Injectable } from "@angular/core";
import { MatDateFormats, NativeDateAdapter } from "@angular/material/core";
import { createLocalDate } from "./date-field.model";

// Gõ tay d/M/yyyy - chấp nhận / - . làm dấu phân cách
const TYPED_DATE_PATTERN = /^(\d{1,2})[/.-](\d{1,2})[/.-](\d{4})$/;
// Lịch Việt Nam bắt đầu từ thứ Hai
const MONDAY = 1;

// Hiển thị qua Intl vi-VN: 16/12/2026, "tháng 12 năm 2026"
export const VN_DATE_FORMATS: MatDateFormats = {
    parse: { dateInput: null },
    display: {
        dateInput: { day: '2-digit', month: '2-digit', year: 'numeric' },
        monthLabel: { month: 'short' },
        monthYearLabel: { month: 'long', year: 'numeric' },
        dateA11yLabel: { day: 'numeric', month: 'long', year: 'numeric' },
        monthYearA11yLabel: { month: 'long', year: 'numeric' },
    },
};

// NativeDateAdapter mặc định parse theo kiểu Mỹ (MM/dd) - viết lại cho dd/MM/yyyy
@Injectable()
export class VnDateAdapter extends NativeDateAdapter {

    override getFirstDayOfWeek(): number {
        return MONDAY;
    }

    // Rỗng = chưa chọn; sai định dạng / ngày không có thật -> invalid (ô báo matDatepickerParse)
    override parse(value: unknown, parseFormat?: unknown): Date | null {
        if (typeof value !== 'string') {
            return super.parse(value, parseFormat);
        }
        const text = value.trim();
        if (text === '') {
            return null;
        }
        const match = TYPED_DATE_PATTERN.exec(text);
        const date = match ? createLocalDate(Number(match[3]), Number(match[2]) - 1, Number(match[1])) : null;
        return date ?? this.invalid();
    }
}