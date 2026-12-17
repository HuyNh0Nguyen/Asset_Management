import { ChangeDetectionStrategy, Component, computed, effect, input, untracked } from "@angular/core";
import { FormControl, FormGroup, ReactiveFormsModule } from "@angular/forms";
import { MatError, MatFormField, MatLabel, MatSuffix } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { MatRadioButton, MatRadioGroup } from "@angular/material/radio";
import { MatOption, MatSelect } from "@angular/material/select";
import { AttributeDataType, AttributeDefinitionResponse, CatalogStatus } from "@api/models";
import { AttributeValues } from "./attribute-values.model";
import { YesNoLabel } from "@core/i18n/labels.vi";
import { ATTRIBUTE_TEXT_MAX_LENGTH, AttributeErrorKey, createAttributeControl, formatAttributeValue, sortDefinitions } from "./attribute-form.utils";
import { attributeViolationMessage } from "./attribute-violation.model";
import { DateField } from "../date-field/date-field";

// Một dòng chỉ đọc cho thuộc tính đã ngừng dùng nhưng tài sản vẫn mang giá trị
interface InactiveAttributeView {
    code: string;
    label: string;
    display: string;
}

@Component({
    selector: 'app-dynamic-attribute-form',
    imports: [ReactiveFormsModule, MatFormField, MatLabel, MatError, MatSuffix, MatInput, MatSelect, MatOption, MatRadioGroup, MatRadioButton, DateField],
    templateUrl: './dynamic-attribute-form.html',
    styleUrl: './dynamic-attribute-form.scss',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DynamicAttributeForm {

    // Định nghĩa thuộc tính của loại tài sản
    readonly definitions = input.required<AttributeDefinitionResponse[]>();
    // Giá trị hiện có (attributes_json); tạo mới thì để rỗng
    readonly values = input<AttributeValues>({});
    // FormGroup do màn hình cha tạo; component tự thêm / bỏ control
    readonly group = input.required<FormGroup>();
    readonly disabled = input(false);

    protected readonly DataType = AttributeDataType;
    protected readonly YesNo = YesNoLabel;
    protected readonly ErrorKey = AttributeErrorKey;
    protected readonly textMaxLength = ATTRIBUTE_TEXT_MAX_LENGTH;

    protected readonly activeDefinitions = computed(() =>
        sortDefinitions(this.definitions().filter((definition) => definition.status === CatalogStatus.ACTIVE)),
    );

    protected readonly inactiveAttributes = computed<InactiveAttributeView[]>(() => {
        const values = this.values();
        return sortDefinitions(this.definitions())
            .filter((definition) => definition.status === CatalogStatus.INACTIVE && values[definition.code] !== undefined)
            .map((definition) => ({
                code: definition.code,
                label: definition.label,
                display: formatAttributeValue(definition, values[definition.code]),
            }));
    });

    constructor() {
        // Dựng lại control mỗi khi định nghĩa / giá trị / trạng thái khóa thay đổi
        effect(() => {
            const group = this.group();
            const definitions = this.activeDefinitions();
            const values = this.values();
            const disabled = this.disabled();
            untracked(() => this.rebuildControls(group, definitions, values, disabled));
        });
    }

    protected controlOf(code: string): FormControl | null {
        return (this.group().get(code) as FormControl | null) ?? null;
    }

    // Lỗi server mang mã lý do - tra câu tiếng Việt
    protected serverMessage(control: FormControl): string {
        return attributeViolationMessage(control.getError(AttributeErrorKey.SERVER));
    }

    // Câu lỗi cho ô ngày; ngày gõ sai do date-field tự báo
    protected dateError(control: FormControl, label: string): string {
        if (!control.touched) {
            return '';
        }
        if (control.hasError('required')) {
            return `Vui lòng nhập ${label}`;
        }
        return control.hasError(AttributeErrorKey.SERVER) ? this.serverMessage(control) : '';
    }

    private rebuildControls(
        group: FormGroup,
        definitions: AttributeDefinitionResponse[],
        values: AttributeValues,
        disabled: boolean,
    ): void {
        Object.keys(group.controls).forEach((code) => group.removeControl(code, { emitEvent: false }));
        definitions.forEach((definition) =>
            group.addControl(definition.code, createAttributeControl(definition, values[definition.code], disabled), {
                emitEvent: false,
            }),
        );
        group.updateValueAndValidity();
    }
}