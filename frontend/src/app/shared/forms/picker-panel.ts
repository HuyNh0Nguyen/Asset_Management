import { MatAutocompleteTrigger } from "@angular/material/autocomplete";

// Mũi tên ▾ cuối ô chọn có gợi ý (đơn vị, nhà cung cấp, người dùng): bấm để mở / đóng danh sách như mat-select.
// Ô nhập tự được focus vì cú bấm lan lên mat-form-field. openPanel không tự kiểm disabled -> chặn ở đây
export function togglePickerPanel(trigger: MatAutocompleteTrigger, disabled: boolean): void {
    if (disabled) {
        return;
    }
    if (trigger.panelOpen) {
        trigger.closePanel();
    } else {
        trigger.openPanel();
    }
}
