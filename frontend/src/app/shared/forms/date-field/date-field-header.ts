import { ChangeDetectionStrategy, ChangeDetectorRef, Component, inject } from "@angular/core";
import { MatButton, MatIconButton } from "@angular/material/button";
import { DateAdapter, MAT_DATE_FORMATS } from "@angular/material/core";
import { MatCalendar, MatCalendarView, MatDatepickerContent, MatDatepickerIntl } from "@angular/material/datepicker";
import { MatIcon } from "@angular/material/icon";
import { DateFieldText } from "./date-field.model";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";

// Chế độ xem của MatCalendar
const CalendarView = {
    MONTH: 'month',
    YEAR: 'year',
    MULTI_YEAR: 'multi-year',
} as const satisfies Record<string, MatCalendarView>;

// Số năm một trang ở chế độ chọn năm (khớp Material)
const YEARS_PER_PAGE = 24;

// Đầu lịch tùy biến: tiêu đề tiếng Việt, chuyển trang, nút "Hôm nay" chọn luôn ngày hiện tại
@Component({
    selector: 'app-date-field-header',
    imports: [MatButton, MatIconButton, MatIcon],
    templateUrl: './date-field-header.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DateFieldHeader {

    private readonly calendar = inject<MatCalendar<Date>>(MatCalendar);
    private readonly content = inject<MatDatepickerContent<Date>>(MatDatepickerContent);
    private readonly adapter = inject<DateAdapter<Date>>(DateAdapter);
    private readonly formats = inject(MAT_DATE_FORMATS);
    private readonly intl = inject(MatDatepickerIntl);

    protected readonly todayLabel = DateFieldText.TODAY;

    constructor() {
        // Lịch đổi trang / chế độ xem -> vẽ lại tiêu đề (OnPush)
        const changeDetector = inject(ChangeDetectorRef);
        this.calendar.stateChanges.pipe(takeUntilDestroyed()).subscribe(() => changeDetector.markForCheck());
    }

    protected periodLabel(): string {
        const active = this.calendar.activeDate;
        switch (this.calendar.currentView) {
            case CalendarView.MONTH: {
                const label = this.adapter.format(active, this.formats.display.monthYearLabel);
                return label.charAt(0).toUpperCase() + label.slice(1);
            }
            case CalendarView.YEAR:
                return String(this.adapter.getYear(active));
            default:
                return DateFieldText.PICK_YEAR;
        }
    }

    protected periodToggleLabel(): string {
        return this.calendar.currentView === CalendarView.MONTH
            ? this.intl.switchToMultiYearViewLabel
            : this.intl.switchToMonthViewLabel;
    }

    protected previousLabel(): string {
        switch (this.calendar.currentView) {
            case CalendarView.MONTH:
                return this.intl.prevMonthLabel;
            case CalendarView.YEAR:
                return this.intl.prevYearLabel;
            default:
                return this.intl.prevMultiYearLabel;
        }
    }

    protected nextLabel(): string {
        switch (this.calendar.currentView) {
            case CalendarView.MONTH:
                return this.intl.nextMonthLabel;
            case CalendarView.YEAR:
                return this.intl.nextYearLabel;
            default:
                return this.intl.nextMultiYearLabel;
        }
    }

    // Lịch ngày -> chọn năm; đang chọn năm / tháng -> về lịch ngày
    protected toggleView(): void {
        this.calendar.currentView = this.calendar.currentView === CalendarView.MONTH
            ? CalendarView.MULTI_YEAR
            : CalendarView.MONTH;
    }

    // MatCalendar tự kẹp activeDate trong min / max
    protected previous(): void {
        this.calendar.activeDate = this.shift(-1);
    }

    protected next(): void {
        this.calendar.activeDate = this.shift(1);
    }

    protected canSelectToday(): boolean {
        const today = this.adapter.today();
        const { minDate, maxDate } = this.calendar;
        return (!minDate || this.adapter.compareTime(today, minDate) >= 0)
            && (!maxDate || this.adapter.compareDate(today, maxDate) <= 0);
    }

    protected selectToday(): void {
        const datepicker = this.content.datepicker;
        datepicker.select(this.adapter.today());
        datepicker.close();
    }

    private shift(step: number): Date {
        const active = this.calendar.activeDate;
        switch (this.calendar.currentView) {
            case CalendarView.MONTH:
                return this.adapter.addCalendarMonths(active, step);
            case CalendarView.YEAR:
                return this.adapter.addCalendarYears(active, step);
            default:
                return this.adapter.addCalendarYears(active, step * YEARS_PER_PAGE);
        }
    }
}