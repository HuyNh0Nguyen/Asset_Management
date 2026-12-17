import { ChangeDetectionStrategy, Component, computed, input } from "@angular/core";
import { AttributeValue, AttributeValues } from "../dynamic-attribute-form/attribute-values.model";
import { CATALOG_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AttributeDefinitionResponse, CatalogStatus } from "@api/models";
import { formatAttributeValue, sortDefinitions } from "../dynamic-attribute-form/attribute-form.utils";

interface AttributeValueRow {
    code: string;
    label: string;
    // null = chưa nhập
    display: string | null;
    required: boolean;
    inactive: boolean;
}

// Hiển thị chỉ đọc giá trị thuộc tính (tab Kỹ thuật): ACTIVE luôn có dòng, INACTIVE chỉ khi còn giá trị
@Component({
    selector: 'app-attribute-value-list',
    templateUrl: './attribute-value-list.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AttributeValueList {

    readonly definitions = input.required<readonly AttributeDefinitionResponse[]>();
    readonly values = input<AttributeValues>({});

    protected readonly notEntered = 'Chưa nhập';
    protected readonly inactiveTag = CATALOG_STATUS_LABELS[CatalogStatus.INACTIVE];

    protected readonly rows = computed<AttributeValueRow[]>(() => {
        const values = this.values();
        return sortDefinitions([...this.definitions()])
            .filter((definition) => definition.status === CatalogStatus.ACTIVE || hasValue(values[definition.code]))
            .map((definition) => {
                const value = values[definition.code];
                const inactive = definition.status === CatalogStatus.INACTIVE;
                return {
                    code: definition.code,
                    label: definition.label,
                    display: hasValue(value) ? formatAttributeValue(definition, value) : null,
                    // Bắt buộc mới thêm mà tài sản cũ chưa có - tô cảnh báo
                    required: definition.required && !inactive,
                    inactive,
                };
            });
    });
}

function hasValue(value: AttributeValue | null | undefined): value is AttributeValue {
    return value !== undefined && value !== null && value !== '';
}