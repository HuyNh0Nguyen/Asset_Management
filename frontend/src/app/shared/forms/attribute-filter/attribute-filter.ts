import { ChangeDetectionStrategy, Component, computed, effect, input, output, signal, untracked } from "@angular/core";
import { ATTRIBUTE_FILTER_OPERATOR_LABELS, AttributeCriterion, AttributeFilterLabel, AttributeFilterOperator, BOOLEAN_FILTER_VALUES, operatorsFor, toAttrParams } from "./attribute-filter.model";
import { MatFormField, MatLabel, MatSuffix } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { MatOption, MatSelect } from "@angular/material/select";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatIcon } from "@angular/material/icon";
import { AttributeDataType, AttributeDefinitionResponse, CatalogStatus } from "@api/models";
import { sortDefinitions } from "../dynamic-attribute-form/attribute-form.utils";
import { CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { FormsModule } from "@angular/forms";
import { DateField } from "../date-field/date-field";

// Một dòng đang soạn - chưa đủ mã + giá trị thì chưa phát ra ngoài
interface DraftRow {
    key: number;
    code: string | null;
    operator: AttributeFilterOperator;
    value: string;
}

// Chọn thuộc tính + toán tử + giá trị theo kiểu. Ô chữ / số phát khi rời ô hoặc Enter - không gọi API mỗi phím
@Component({
    selector: 'app-attribute-filter',
    imports: [FormsModule, MatFormField, MatLabel, MatSuffix, MatInput, MatSelect, MatOption, MatButton, MatIconButton, MatIcon, DateField],
    templateUrl: './attribute-filter.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AttributeFilter {

    // Định nghĩa của loại đã chọn - kể cả INACTIVE (giá trị cũ vẫn tra được)
    readonly definitions = input.required<readonly AttributeDefinitionResponse[]>();
    readonly criteria = input<readonly AttributeCriterion[]>([]);
    readonly criteriaChange = output<AttributeCriterion[]>();

    protected readonly rows = signal<DraftRow[]>([]);
    protected readonly sortedDefinitions = computed(() => sortDefinitions([...this.definitions()]));
    private readonly byCode = computed(() => new Map(this.definitions().map((definition) => [definition.code, definition])));

    protected readonly DataType = AttributeDataType;
    protected readonly label = AttributeFilterLabel;
    protected readonly operatorLabels = ATTRIBUTE_FILTER_OPERATOR_LABELS;
    protected readonly booleanValues = BOOLEAN_FILTER_VALUES;
    protected readonly inactiveStatus = CatalogStatus.INACTIVE;
    protected readonly inactiveSuffix = ` · ${CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE]}`;

    private nextKey = 0;
    private lastEmitted = '';

    constructor() {
        effect(() => {
            const incoming = this.criteria();
            untracked(() => this.syncRows(incoming));
        });
    }

    protected definitionOf(row: DraftRow): AttributeDefinitionResponse | undefined {
        return row.code ? this.byCode().get(row.code) : undefined;
    }

    protected operatorsOf(row: DraftRow): AttributeFilterOperator[] {
        return operatorsFor(this.definitionOf(row)?.dataType);
    }

    protected addRow(): void {
        this.rows.update((list) => [...list, this.newRow()]);
    }

    protected removeRow(key: number): void {
        this.rows.update((list) => list.filter((row) => row.key !== key));
        this.emit();
    }

    // Đổi thuộc tính: toán tử về EQ, giá trị xóa
    protected setCode(key: number, code: string): void {
        this.patchRow(key, { code, operator: AttributeFilterOperator.EQ, value: '' });
        this.emit();
    }

    protected setOperator(key: number, operator: AttributeFilterOperator): void {
        this.patchRow(key, { operator });
        this.emit();
    }

    protected setValue(key: number, value: string): void {
        this.patchRow(key, { value });
        this.emit();
    }

    // Ô ngày gõ dở (null) không phát - bỏ điều kiện bằng nút ×
    protected setDate(key: number, value: string | null): void {
        if (value) {
            this.setValue(key, value);
        }
    }

    private patchRow(key: number, patch: Partial<DraftRow>): void {
        this.rows.update((list) => list.map((row) => (row.key === key ? { ...row, ...patch } : row)));
    }

    private newRow(criterion?: AttributeCriterion): DraftRow {
        return {
            key: this.nextKey++,
            code: criterion?.code ?? null,
            operator: criterion?.operator ?? AttributeFilterOperator.EQ,
            value: criterion?.value ?? '',
        };
    }

    // URL đổi từ ngoài (quay lại, xóa bộ lọc) thì dựng lại; trùng lần phát gần nhất thì giữ dòng đang soạn
    private syncRows(incoming: readonly AttributeCriterion[]): void {
        const serialized = serialize(incoming);
        if (serialized === this.lastEmitted) {
            return;
        }
        this.lastEmitted = serialized;
        this.rows.set(incoming.map((criterion) => this.newRow(criterion)));
    }

    private emit(): void {
        const complete: AttributeCriterion[] = [];
        for (const row of this.rows()) {
            const value = row.value.trim();
            if (row.code !== null && value !== '') {
                complete.push({ code: row.code, operator: row.operator, value });
            }
        }
        const serialized = serialize(complete);
        if (serialized !== this.lastEmitted) {
            this.lastEmitted = serialized;
            this.criteriaChange.emit(complete);
        }
    }
}

function serialize(criteria: readonly AttributeCriterion[]): string {
    return toAttrParams(criteria).join('\n');
}