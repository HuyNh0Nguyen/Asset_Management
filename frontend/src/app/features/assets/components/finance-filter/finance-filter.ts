import { ChangeDetectionStrategy, Component, input, output } from "@angular/core";
import { MatFormField, MatLabel } from "@angular/material/form-field";
import { MatOption, MatSelect } from "@angular/material/select";
import { FINANCE_RECORDED_OPTIONS } from "../../data/finance-ui";
import { FinanceMessage } from "../../finance-messages";

// Ô lọc "Tài chính" - chỉ dựng khi có ASSET_FINANCE_VIEW (thiếu quyền mà gửi financeRecorded -> 403)
@Component({
    selector: 'app-finance-filter',
    imports: [MatFormField, MatLabel, MatSelect, MatOption],
    template: `
        <mat-form-field appearance="outline" class="form-field-full">
            <mat-label>{{ label }}</mat-label>
            <mat-select [value]="value()" (selectionChange)="valueChange.emit($event.value)">
                @for (option of options; track option.label) {
                    <mat-option [value]="option.value">{{ option.label }}</mat-option>
                }
            </mat-select>
        </mat-form-field>
    `,
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FinanceFilter {

    readonly value = input<boolean | null>(null);
    readonly valueChange = output<boolean | null>();

    protected readonly label = FinanceMessage.TAB_LABEL;
    protected readonly options = FINANCE_RECORDED_OPTIONS;
}