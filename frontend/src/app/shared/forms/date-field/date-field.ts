import { ChangeDetectionStrategy, ChangeDetectorRef, Component, computed, forwardRef, inject, input } from "@angular/core";
import { ControlValueAccessor, FormControl, FormControlStatus, NG_VALIDATORS, NG_VALUE_ACCESSOR, ReactiveFormsModule, ValidationErrors, Validator } from "@angular/forms";
import { MatIconButton } from "@angular/material/button";
import { DateAdapter, ErrorStateMatcher, MAT_DATE_FORMATS, MAT_DATE_LOCALE } from "@angular/material/core";
import { MatDatepicker, MatDatepickerInput, MatDatepickerIntl, MatDatepickerToggle, MatDatepickerToggleIcon } from "@angular/material/datepicker";
import { MatError, MatFormField, MatHint, MatLabel, MatSuffix } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { DATE_FIELD_PHONE_QUERY, DATE_LOCALE, DateFieldErrorKey, DateFieldText, DatepickerErrorKey, dateToIso, isoToDate } from "./date-field.model";
import { VN_DATE_FORMATS, VnDateAdapter } from "./vn-date-adapter";
import { VnDatepickerIntl } from "./vn-datepicker-intl";
import { takeUntilDestroyed, toSignal } from "@angular/core/rxjs-interop";
import { BreakpointObserver } from "@angular/cdk/layout";
import { map } from "rxjs";
import { DateFieldHeader } from "./date-field-header";

// Ô ngày dùng chung: lịch tiếng Việt, gõ tay dd/mm/yyyy, nút xóa, điện thoại mở dạng hộp thoại.
// Giá trị với form = 'YYYY-MM-DD' | null (khớp LocalDate của server)
@Component({
    selector: 'app-date-field',
    imports: [
        ReactiveFormsModule,
        MatFormField,
        MatLabel,
        MatHint,
        MatError,
        MatSuffix,
        MatInput,
        MatIconButton,
        MatIcon,
        MatDatepicker,
        MatDatepickerInput,
        MatDatepickerToggle,
        MatDatepickerToggleIcon,
    ],
    templateUrl: './date-field.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [
        { provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => DateField), multi: true },
        { provide: NG_VALIDATORS, useExisting: forwardRef(() => DateField), multi: true },
        // Cấu hình lịch gói trong component - không cần provider toàn app
        { provide: MAT_DATE_LOCALE, useValue: DATE_LOCALE },
        { provide: DateAdapter, useClass: VnDateAdapter },
        { provide: MAT_DATE_FORMATS, useValue: VN_DATE_FORMATS },
        { provide: MatDatepickerIntl, useClass: VnDatepickerIntl },
    ],
})
export class DateField implements ControlValueAccessor, Validator {

    private readonly adapter = inject<DateAdapter<Date>>(DateAdapter);
    private readonly changeDetector = inject(ChangeDetectorRef);

    readonly label = input.required<string>();
    readonly hint = input('');
    // Câu lỗi do màn hình cha quyết định (bắt buộc, lỗi server...); rỗng = không lỗi
    readonly error = input('');
    readonly required = input(false);
    // Giới hạn dạng 'YYYY-MM-DD'
    readonly min = input<string | null>(null);
    readonly max = input<string | null>(null);

    protected readonly dateControl = new FormControl<Date | null>(null);
    protected readonly minDate = computed(() => isoToDate(this.min()));
    protected readonly maxDate = computed(() => isoToDate(this.max()));
    protected readonly isPhone = toSignal(
        inject(BreakpointObserver).observe(DATE_FIELD_PHONE_QUERY).pipe(map((state) => state.matches)),
        { initialValue: false },
    );
    protected readonly header = DateFieldHeader;
    protected readonly text = DateFieldText;
    // Đỏ khi cha báo lỗi, hoặc khi ô tự phát hiện ngày sai sau khi đã chạm vào
    protected readonly errorMatcher: ErrorStateMatcher = {
        isErrorState: () => this.error() !== '' || (this.dateControl.touched && this.ownError() !== null),
    };

    private lastValue: string | null = null;
    private lastStatus: FormControlStatus = this.dateControl.status;
    private onChange: (value: string | null) => void = () => undefined;
    private onTouched: () => void = () => undefined;
    private onValidatorChange: () => void = () => undefined;

    constructor() {
        this.dateControl.valueChanges.pipe(takeUntilDestroyed()).subscribe((date) => {
            const value = dateToIso(date);
            const status = this.dateControl.status;
            if (value !== this.lastValue) {
                this.lastValue = value;
                this.onChange(value);
            } else if (status !== this.lastStatus) {
                // Cùng giá trị nhưng đổi hợp lệ (VD gõ sai khi ô đang trống) -> chỉ kiểm lại control cha
                this.onValidatorChange();
            }
            this.lastStatus = status;
            this.changeDetector.markForCheck();
        });
    }

    // Lỗi của chính ô: gõ sai định dạng, ngoài khoảng cho phép
    protected ownError(): string | null {
        const errors = this.dateControl.errors;
        if (errors?.[DatepickerErrorKey.PARSE]) {
            return DateFieldText.INVALID;
        }
        const min = this.minDate();
        if (errors?.[DatepickerErrorKey.MIN] && min) {
            return `${DateFieldText.MIN} ${this.display(min)}`;
        }
        const max = this.maxDate();
        if (errors?.[DatepickerErrorKey.MAX] && max) {
            return `${DateFieldText.MAX} ${this.display(max)}`;
        }
        return null;
    }

    protected hasValue(): boolean {
        return this.dateControl.value !== null;
    }

    protected clear(): void {
        this.dateControl.setValue(null);
        this.markTouched();
    }

    protected markTouched(): void {
        this.dateControl.markAsTouched();
        this.onTouched();
    }

    writeValue(value: string | null): void {
        const date = isoToDate(value);
        this.lastValue = dateToIso(date);
        this.dateControl.setValue(date, { emitEvent: false });
        this.lastStatus = this.dateControl.status;
        this.changeDetector.markForCheck();
    }

    registerOnChange(fn: (value: string | null) => void): void {
        this.onChange = fn;
    }

    registerOnTouched(fn: () => void): void {
        this.onTouched = fn;
    }

    setDisabledState(disabled: boolean): void {
        if (disabled) {
            this.dateControl.disable({ emitEvent: false });
        } else {
            this.dateControl.enable({ emitEvent: false });
        }
        this.changeDetector.markForCheck();
    }

    // Báo lên control cha để form không lưu ngày gõ dở / ngoài khoảng
    validate(): ValidationErrors | null {
        const errors = this.dateControl.errors;
        if (errors?.[DatepickerErrorKey.PARSE]) {
            return { [DateFieldErrorKey.INVALID]: true };
        }
        if (errors?.[DatepickerErrorKey.MIN]) {
            return { [DateFieldErrorKey.MIN]: true };
        }
        if (errors?.[DatepickerErrorKey.MAX]) {
            return { [DateFieldErrorKey.MAX]: true };
        }
        return null;
    }

    registerOnValidatorChange(fn: () => void): void {
        this.onValidatorChange = fn;
    }

    private display(date: Date): string {
        return this.adapter.format(date, VN_DATE_FORMATS.display.dateInput);
    }
}