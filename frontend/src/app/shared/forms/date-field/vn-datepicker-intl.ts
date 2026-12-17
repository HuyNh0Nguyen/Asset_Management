import { Injectable } from "@angular/core";
import { MatDatepickerIntl } from "@angular/material/datepicker";

// Nhãn trợ năng của datepicker bằng tiếng Việt
@Injectable()
export class VnDatepickerIntl extends MatDatepickerIntl {
    override calendarLabel = 'Lịch';
    override openCalendarLabel = 'Mở lịch';
    override closeCalendarLabel = 'Đóng lịch';
    override prevMonthLabel = 'Tháng trước';
    override nextMonthLabel = 'Tháng sau';
    override prevYearLabel = 'Năm trước';
    override nextYearLabel = 'Năm sau';
    override prevMultiYearLabel = 'Các năm trước';
    override nextMultiYearLabel = 'Các năm sau';
    override switchToMonthViewLabel = 'Chọn ngày';
    override switchToMultiYearViewLabel = 'Chọn tháng và năm';
}