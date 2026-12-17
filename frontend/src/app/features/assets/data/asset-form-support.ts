import { DestroyRef, inject, signal } from "@angular/core";
import { AssetReferenceStore } from "./asset-reference.store";
import { ToastService } from "@shared/ui/toast/toast.service";
import { Subscription } from "rxjs";
import { AttributeDefinitionResponse, ErrorCode, FieldErrorDetail } from "@api/models";
import { AttributeValues } from "@shared/forms/dynamic-attribute-form/attribute-values.model";
import { AbstractControl, FormGroup } from "@angular/forms";
import { applyAttributeFieldErrors, buildAttributesPayload, withoutAttributes } from "@shared/forms/dynamic-attribute-form/attribute-form.utils";
import { hasDefinitionChange } from "@shared/forms/dynamic-attribute-form/attribute-violation.model";
import { AssetMessage } from "../assets-messages";
import { AssetErrorKey } from "./asset-ui";
import { ERROR_MESSAGES_VI } from "@core/i18n/error-messages.vi";

// Khối thuộc tính của trang nhập / sửa: định nghĩa + giá trị + FormGroup cho dynamic-attribute-form.
// Tạo trong field initializer của component (cần injection context)
export class AttributeSection {

    private readonly reference = inject(AssetReferenceStore);
    private readonly toast = inject(ToastService);
    private request: Subscription | null = null;

    readonly typeId = signal<string | null>(null);
    readonly definitions = signal<AttributeDefinitionResponse[]>([]);
    // Giá trị ban đầu (sửa: attributes của bản ghi, gồm cả khóa INACTIVE)
    readonly values = signal<AttributeValues>({});
    readonly group = new FormGroup({});

    constructor() {
        inject(DestroyRef).onDestroy(() => this.request?.unsubscribe());
    }

    // Luôn nạp mới định nghĩa; đổi loại thì bỏ giá trị cũ
    load(typeId: string | null, values: AttributeValues = {}): void {
        this.request?.unsubscribe();
        this.typeId.set(typeId);
        if (!typeId) {
            this.definitions.set([]);
            this.values.set({});
            return;
        }
        this.request = this.reference.definitionsOf(typeId, true).subscribe({
            next: (definitions) => {
                this.values.set(values);
                this.definitions.set(definitions);
            },
            error: () => undefined,
        });
    }

    payload(): AttributeValues {
        return buildAttributesPayload(this.group);
    }

    // 400: gắn mã lý do vào ô; định nghĩa vừa đổi -> nạp lại, giữ giá trị còn hợp lệ
    applyErrors(fieldErrors: readonly FieldErrorDetail[]): void {
        const violations = applyAttributeFieldErrors(this.group, fieldErrors);
        if (hasDefinitionChange(violations)) {
            this.toast.warning(AssetMessage.DEFINITIONS_CHANGED);
            this.load(this.typeId(), this.keptValues(violations.map((violation) => violation.code)));
        }
    }

    // Giá trị đang nhập + khóa không có ô (ngừng dùng / mồ côi), bỏ các khóa vừa bị từ chối
    private keptValues(rejected: readonly string[]): AttributeValues {
        const activeCodes = new Set(Object.keys(this.group.controls));
        const carried = Object.fromEntries(Object.entries(this.values()).filter(([code]) => !activeCodes.has(code)));
        return withoutAttributes({ ...carried, ...this.payload() }, rejected);
    }
}

// Ba ô tham chiếu chung của form tài sản và lô
export interface ReferenceControls {
    assetTypeId: AbstractControl<string | null>;
    supplierId: AbstractControl<string | null>;
    managingUnitId: AbstractControl<string | null>;
}

// Lỗi nghiệp vụ từ server -> câu lỗi dưới ô
export function rejectControl(control: AbstractControl, message: string): void {
    control.setErrors({ [AssetErrorKey.REJECTED]: message });
    control.markAsTouched();
}

// Lỗi tham chiếu chung (loại, nhà cung cấp, đơn vị): nạp lại dữ liệu + báo tại ô. false = không thuộc nhóm này
export function handleReferenceError(
    code: ErrorCode | null | undefined,
    controls: ReferenceControls,
    reference: AssetReferenceStore,
    toast: ToastService,
): boolean {
    switch (code) {
        case ErrorCode.ASSET_TYPE_INACTIVE:
        case ErrorCode.ASSET_TYPE_TRACKING_MODE_MISMATCH:
            toast.error(ERROR_MESSAGES_VI[code]);
            reference.reloadTypes();
            controls.assetTypeId.setValue(null);
            return true;
        case ErrorCode.SUPPLIER_INACTIVE:
            reference.reloadSuppliers();
            rejectControl(controls.supplierId, ERROR_MESSAGES_VI[code]);
            return true;
        case ErrorCode.ORG_UNIT_INACTIVE:
        case ErrorCode.ORG_UNIT_TYPE_NOT_ALLOWED:
        case ErrorCode.ORG_UNIT_OUT_OF_SCOPE:
            reference.reloadOrgUnits();
            reference.reloadManagingUnits();
            rejectControl(controls.managingUnitId, ERROR_MESSAGES_VI[code]);
            return true;
        default:
            return false;
    }
}