import { ChangeDetectionStrategy, Component, computed, effect, forwardRef, input, signal, untracked } from "@angular/core";
import { ControlValueAccessor, FormControl, NG_VALUE_ACCESSOR, ReactiveFormsModule } from "@angular/forms";
import { MatAutocomplete, MatAutocompleteSelectedEvent, MatAutocompleteTrigger, MatOption } from "@angular/material/autocomplete";
import { ErrorStateMatcher } from "@angular/material/core";
import { MatError, MatFormField, MatHint, MatLabel, MatSuffix } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { togglePickerPanel } from "../picker-panel";
import { CatalogStatus, SupplierOptionResponse } from "@api/models";
import { SupplierPickerMode } from "./supplier-picker.model";
import { takeUntilDestroyed, toSignal } from "@angular/core/rxjs-interop";
import { normalizeSearchText } from "@shared/text/normalize-search-text";
import { CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";

// Bộ chọn nhà cung cấp dùng chung. Giá trị = id. Không gọi API: bên dùng truyển options (khuôn org-unit-picker)
@Component({
    selector: 'app-supplier-picker',
    imports: [
        ReactiveFormsModule,
        MatFormField,
        MatLabel,
        MatHint,
        MatError,
        MatSuffix,
        MatIcon,
        MatInput,
        MatAutocomplete,
        MatAutocompleteTrigger,
        MatOption,
    ],
    templateUrl: './supplier-picker.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => SupplierPicker ), multi: true }],
})
export class SupplierPicker implements ControlValueAccessor {

    readonly options = input.required<readonly SupplierOptionResponse[]>();
    readonly mode = input<SupplierPickerMode>(SupplierPickerMode.WRITE);
    // Giá trị đang lưu: vẫn hiện ở chế độ ghi dù đã ngừng dùng - giữ nguyên được, không chọn mới được
    readonly currentId = input<string | null>(null);
    readonly label = input('Nhà cung cấp');
    readonly hint = input('');
    // Câu lỗi do màn hình cha quyết định (bắt buộc, lỗi server...); rỗng = không lỗi
    readonly error = input('');

    // Viền đỏ + câu lỗi nằm trong vùng subscript của chính ô, thay cho <p> bên ngoài
    protected readonly errorMatcher: ErrorStateMatcher = { isErrorState: () => this.error() !== '' };

    // Ô nhập: chuỗi khi đang gõ, đối tượng khi đã chọn
    protected readonly textControl = new FormControl<string | SupplierOptionResponse | null>('');
    private readonly selectedId = signal<string | null>(null);
    private readonly textValue = toSignal(this.textControl.valueChanges, { initialValue: this.textControl.value });

    private readonly query = computed(() => {
        const value = this.textValue();
        return typeof value === 'string' ? normalizeSearchText(value) : '';
    });

    protected readonly visibleOptions = computed(() => {
        const writeMode = this.mode() === SupplierPickerMode.WRITE;
        const keepId = this.currentId();
        const query = this.query();
        return this.options()
            .filter((option) => !writeMode || option.status === CatalogStatus.ACTIVE || option.id === keepId)
            .filter((option) => !query || matchesSupplier(option, query));
    });

    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly inactiveSuffix = ` · ${CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE]}`;
    
    private onChange: (value: string | null) => void = () => undefined;
    private onTouched: () => void = () => undefined;

    constructor() {
        // Gõ lại sau khi đã chọn -> bỏ lựa chọn cũ
        this.textControl.valueChanges.pipe(takeUntilDestroyed()).subscribe((value) => {
            if (typeof value === 'string' && this.selectedId() !== null) {
                this.selectedId.set(null);
                this.onChange(null);
            }
        });
        // writeValue có thể tới trước options - hiện tên khi đủ cả hai
        effect(() => {
            const id = this.selectedId();
            const option = id ? this.options().find((item) => item.id === id) : undefined;
            untracked(() => {
                const current = this.textControl.value;
                if (option && (typeof current !== 'object' || current?.id !== option.id)) {
                    this.textControl.setValue(option, { emitEvent: false });
                }
            });
        });
    }

    protected readonly displayWith = (value: string | SupplierOptionResponse | null): string =>
        typeof value === 'string' ? value : value ? `${value.name} (${value.code})` : '';

    protected togglePanel(trigger: MatAutocompleteTrigger): void {
        togglePickerPanel(trigger, this.textControl.disabled);
    }

    protected onSelected(event: MatAutocompleteSelectedEvent): void {
        const option = event.option.value as SupplierOptionResponse;
        this.selectedId.set(option.id);
        this.onChange(option.id);
        this.onTouched();
    }

    protected onBlur(): void {
        this.onTouched();
    }

    writeValue(value: string | null): void {
        this.selectedId.set(value);
        if (!value) {
            this.textControl.setValue('', { emitEvent: false });
        }
    }

    registerOnChange(fn: (value: string | null) => void): void {
        this.onChange = fn;
    }

    registerOnTouched(fn: () => void): void {
        this.onTouched = fn;
    }

    setDisabledState(disabled: boolean): void {
        if (disabled) {
            this.textControl.disable({ emitEvent: false });
        } else {
            this.textControl.enable({ emitEvent: false });
        }
    }
}

// normalizedQuery đã qua normalizeSearchText
function matchesSupplier(option: SupplierOptionResponse, normalizedQuery: string): boolean {
    return normalizeSearchText(option.name).includes(normalizedQuery)
        || option.code.toLowerCase().includes(normalizedQuery);
}