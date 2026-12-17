import { AssetListTab } from "./data/asset-ui";

// Câu toast, gợi ý, tiêu đề của feature tài sản
export enum AssetMessage {
    LIST_TITLE = 'Tài sản',
    ASSET_CREATE_TITLE = 'Nhập tài sản',
    ASSET_EDIT_TITLE = 'Sửa tài sản',
    BATCH_CREATE_TITLE = 'Nhập lô',
    BATCH_EDIT_TITLE = 'Sửa lô',
    ASSET_UPDATED = 'Đã lưu thay đổi tài sản',
    BATCH_UPDATED = 'Đã lưu thay đổi lô',
    ASSET_DELETED = 'Đã xóa tài sản nhập nhầm',
    BATCH_DELETED = 'Đã xóa lô nhập nhầm',
    ASSET_DELETE_TITLE = 'Xóa tài sản nhập nhầm',
    BATCH_DELETE_TITLE = 'Xóa lô nhập nhầm',
    SERIAL_HINT = 'Duy nhất trong loại, tính cả tài sản đã thanh lý',
    BATCH_NAME_HINT = 'Lô cùng loại, cùng tên được gộp một nhóm ở tab Tồn kho theo lô',
    QUANTITY_LOCKED = 'Lô đã có biến động - không đổi được số lượng nhập',
    NO_TYPE = 'Chưa có loại tài sản đang dùng theo phương thức này',
    NO_SUPPLIER = 'Cần ít nhất một nhà cung cấp đang dùng (Danh mục > Nhà cung cấp)',
    NO_MANAGING_UNIT = 'Bạn chưa được phân quyền nhập vào đơn vị nào',
    PICK_TYPE_FIRST = 'Chọn loại tài sản để nhập thuộc tính',
    DEFINITIONS_CHANGED = 'Bộ thuộc tính của loại vừa thay đổi - đã nạp lại, vui lòng kiểm tra',
    EDIT_NOT_ALLOWED = 'Bạn không có quyền sửa bản ghi này',
    NO_TECHNICAL_NOTE = 'Chưa có ghi chú',
    EMPTY_VALUE = '—',
    EMPTY_FILTERED = 'Không có kết quả phù hợp bộ lọc',
    EMPTY_ASSETS = 'Chưa có tài sản cá biệt nào',
    EMPTY_ASSETS_CREATE = 'Chưa có tài sản cá biệt nào - bấm "Nhập tài sản" để bắt đầu',
    EMPTY_BATCHES = 'Chưa có lô nào',
    EMPTY_BATCHES_CREATE = 'Chưa có lô nào - bấm "Nhập lô" để bắt đầu',
}

// Đối tượng trong câu xác nhận
export enum AssetKindLabel {
    ASSET = 'tài sản',
    BATCH = 'lô',
}

export function assetCreatedMessage(code: string): string {
    return `Đã nhập tài sản ${code}`;
}

export function batchCreatedMessage(code: string): string {
    return `Đã nhập lô ${code}`;
}

// Mã đã cấp không bao giờ cấp lại
export function deleteConfirmMessage(kind: AssetKindLabel, code: string, name: string): string {
    return `Xóa ${kind} ${code} - ${name}? Thao tác không hoàn tác được. Mã ${code} sẽ không được cấp lại.`;
}

export function emptyListMessage(tab: AssetListTab, filtered: boolean, canCreate: boolean): string {
    if (filtered) {
        return AssetMessage.EMPTY_FILTERED;
    }
    if (tab === AssetListTab.BATCHES) {
        return canCreate ? AssetMessage.EMPTY_BATCHES_CREATE : AssetMessage.EMPTY_BATCHES;
    }
    return canCreate ? AssetMessage.EMPTY_ASSETS_CREATE : AssetMessage.EMPTY_ASSETS;
}