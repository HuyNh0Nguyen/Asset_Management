import { ChangeDetectionStrategy, Component, input, output } from "@angular/core";
import { FormArray, ReactiveFormsModule } from "@angular/forms";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatError, MatFormField, MatLabel } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { MatTooltip } from "@angular/material/tooltip";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { createOptionGroup, OptionErrorKey, OptionFormGroup } from "./attribute-option-form";
import { AttributeOptionResponse, AttributeOptionUsageResponse } from "@api/models";
import { OPTION_MAX_COUNT } from "../../data/catalog-ui";
import { CODE_MAX_LENGTH, NAME_MAX_LENGTH } from "@shared/forms/code-format";
import { CatalogMessage, optionInUseTooltip, optionUsageLabel } from "../../catalog-messages";
import { StatusTone } from "@shared/ui/status-chip/status-tone";

// Mã đã lưu cố định, nhãn sửa được; ↑ / ↓ đổi thứ tự (thứ tự mảng = thứ tự hiển thị); không kéo thả
@Component({
    selector: 'app-attribute-option-editor',
    imports: [ReactiveFormsModule, MatFormField, MatLabel, MatError, MatInput, MatButton, MatIconButton, MatIcon, MatTooltip, StatusChip],
    templateUrl: './attribute-option-editor.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AttributeOptionEditor {

    readonly options = input.required<FormArray<OptionFormGroup>>();
    // Số tài sản / lô dùng từng mã - từ endpoint usage
    readonly usage = input<ReadonlyMap<string, AttributeOptionUsageResponse>>(new Map());
    readonly invalid = input(false);
    // Lựa chọn ĐÃ LƯU vừa bị bỏ - hộp thoại trả lại nếu server báo đang dùng
    readonly removed = output<AttributeOptionResponse>();

    protected readonly maxCount = OPTION_MAX_COUNT;
    protected readonly codeMaxLength = CODE_MAX_LENGTH;
    protected readonly labelMaxLength = NAME_MAX_LENGTH;
    protected readonly message = CatalogMessage;
    protected readonly errorKey = OptionErrorKey;
    protected readonly infoTone = StatusTone.INFO;

    protected add(): void {
        const array = this.options();
        if (array.length < OPTION_MAX_COUNT) {
            array.push(createOptionGroup());
        }
    }

    protected remove(index: number): void {
        const array = this.options();
        const group = array.at(index);
        if (!this.canRemove(group)) {
            return;
        }
        array.removeAt(index);
        array.markAsDirty();
        const { code, label, persisted } = group.getRawValue();
        if (persisted) {
            this.removed.emit({ code, label });
        }
    }

    protected move(index: number, delta: number): void {
        const array = this.options();
        const group = array.at(index);
        array.removeAt(index, { emitEvent: false });
        array.insert(index + delta, group);
        array.markAsDirty();
    }

    // Tự viết hoa mã của lựa chọn mới
    protected upperCaseCode(group: OptionFormGroup): void {
        const control = group.controls.code;
        const upper = control.value.toUpperCase();
        if (upper !== control.value) {
            control.setValue(upper);
        }
    }

    // Mã đã lưu đang được tài sản / lô dùng -> không bỏ được
    protected canRemove(group: OptionFormGroup): boolean {
        return !group.controls.persisted.value || this.usageOf(group)?.removable !== false;
    }

    protected usageOf(group: OptionFormGroup): AttributeOptionUsageResponse | undefined {
        return this.usage().get(group.controls.code.value);
    }

    protected removeTooltip(group: OptionFormGroup): string {
        const usage = this.usageOf(group);
        return usage && !this.canRemove(group) ? optionInUseTooltip(usage.count) : '';
    }

    protected usageLabel(count: number): string {
        return optionUsageLabel(count);
    }
}