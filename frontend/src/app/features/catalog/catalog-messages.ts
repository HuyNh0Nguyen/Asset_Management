import { CatalogUsageResponse } from "@api/models";

// Câu toast, gợi ý, tiêu đề xác nhận của vùng Danh mục
export enum CatalogMessage {
    ASSET_TYPE_CREATED = 'Đã thêm loại tài sản',
    ASSET_TYPE_UPDATED = 'Đã cập nhật loại tài sản',
    ASSET_TYPE_DEACTIVATED = 'Đã ngừng dùng loại tài sản',
    ASSET_TYPE_REACTIVATED = 'Đã kích hoạt lại loại tài sản',
    ASSET_TYPE_DELETED = 'Đã xóa loại tài sản',
    ATTRIBUTE_CREATED = 'Đã thêm thuộc tính',
    ATTRIBUTE_UPDATED = 'Đã cập nhật thuộc tính',
    ATTRIBUTE_DEACTIVATED = 'Đã ngừng dùng thuộc tính',
    ATTRIBUTE_REACTIVATED = 'Đã kích hoạt lại thuộc tính',
    SUPPLIER_CREATED = 'Đã thêm nhà cung cấp',
    SUPPLIER_UPDATED = 'Đã cập nhật nhà cung cấp',
    SUPPLIER_DEACTIVATED = 'Đã ngừng dùng nhà cung cấp',
    SUPPLIER_REACTIVATED = 'Đã kích hoạt lại nhà cung cấp',
    SUPPLIER_DELETED = 'Đã xóa nhà cung cấp',

    ASSET_TYPE_DEACTIVATE_TITLE = 'Ngừng dùng loại tài sản',
    ASSET_TYPE_REACTIVATE_TITLE = 'Kích hoạt lại loại tài sản',
    ASSET_TYPE_DELETE_TITLE = 'Xóa loại tài sản',
    ATTRIBUTE_DEACTIVATE_TITLE = 'Ngừng dùng thuộc tính',
    ATTRIBUTE_REACTIVATE_TITLE = 'Kích hoạt lại thuộc tính',
    SUPPLIER_DEACTIVATE_TITLE = 'Ngừng dùng nhà cung cấp',
    SUPPLIER_REACTIVATE_TITLE = 'Kích hoạt lại nhà cung cấp',
    SUPPLIER_DELETE_TITLE = 'Xóa nhà cung cấp',

    ASSET_TYPE_DEACTIVATE_NOTE = 'Tài sản đã có không bị ảnh hưởng; loại không còn trong danh sách chọn khi nhập mới',
    ASSET_TYPE_DELETE_NOTE = 'Toàn bộ định nghĩa thuộc tính của loại cũng bị xóa. Thao tác không hoàn tác được',
    ATTRIBUTE_DEACTIVATE_NOTE = 'Thuộc tính ẩn khỏi form nhập; giá trị đã nhập trên tài sản vẫn được giữ',
    ATTRIBUTE_REACTIVATE_NOTE = 'Thuộc tính hiện lại trên form nhập; nếu bắt buộc, tài sản thiếu giá trị được kiểm ở lần sửa kế tiếp',
    SUPPLIER_DEACTIVATE_NOTE = 'Tài sản đang gắn nhà cung cấp này không bị ảnh hưởng; nhà cung cấp không còn trong danh sách chọn khi nhập mới',
    SUPPLIER_DELETE_NOTE = 'Thao tác không hoàn tác được',
    REACTIVATE_NOTE = 'Mục này sẽ xuất hiện lại trong danh sách chọn khi nhập mới',

    ASSET_TYPE_CODE_HINT = 'Tiền tố mã tài sản (VD LAP -> LAP-2026-00042); không đổi được sau khi tạo',
    ATTRIBUTE_CODE_HINT = 'Chữ thường, số, gạch dưới; bắt đầu bằng chữ; không đổi được sau khi tạo',
    SUPPLIER_CODE_HINT = 'Chữ in hoa, số, gạch dưới; không đổi được sau khi tạo',
    OPTION_EDITOR_HINT = 'Mã là danh tính của lựa chọn: mã đã lưu không đổi được, chỉ sửa nhãn. Thứ tự danh sách là thứ tự hiển thị',
    REQUIRED_ON_USED_TYPE_HINT = 'Tài sản cũ hiện "chưa nhập" và được kiểm ở lần sửa kế tiếp',
    DEADLINE_TRACKED_HINT = 'Đưa thuộc tính vào widget "Sắp đến hạn" của Dashboard',
    ATTRIBUTE_TABLE_HINT = 'Thuộc tính ngừng dùng ẩn khỏi form nhập nhưng giá trị đã nhập vẫn được giữ',
    PREVIEW_HINT = 'Form nhập tài sản của loại này sẽ hiển thị như dưới đây (chỉ để xem, không lưu)',

    ASSET_TYPE_EMPTY = 'Chưa có loại tài sản nào',
    ASSET_TYPE_NO_MATCH = 'Không có loại tài sản phù hợp',
    ATTRIBUTE_EMPTY = 'Loại này chưa khai thuộc tính nào',
    SUPPLIER_EMPTY_NOTE = 'Cần ít nhất một nhà cung cấp trước khi nhập tài sản. Tài sản không rõ nguồn gán vào một nhà cung cấp khai riêng, VD mã UNKNOWN',
    SUPPLIER_NO_MATCH = 'Không có nhà cung cấp phù hợp',

    HOLDERS_GROUP_LABEL = 'Tài sản / lô đang mang giá trị',
    DISPOSED_LABEL = 'Đã thanh lý',
    USAGE_LOADING = 'Đang kiểm tra dữ liệu đang dùng...',
    OPTIONS_REQUIRED = 'Kiểu "Chọn từ danh sách" cần ít nhất một lựa chọn',
    OPTION_CODES_DUPLICATE = 'Mã lựa chọn bị trùng',
}

// "Tên" (MÃ) trong câu xác nhận
export function confirmTarget(name: string, code: string): string {
    return `"${name}" (${code})`;
}

export function usageSummary(usage: CatalogUsageResponse): string {
    return `${usage.assetCount} tài sản · ${usage.batchCount} lô`;
}

export function trackingModeLockedReason(usage: CatalogUsageResponse): string {
    return `Loại đã có ${usage.assetCount} tài sản / ${usage.batchCount} lô - không đổi được phương thức quản lý`;
}

export function typeChangeBlockedReason(valueCount: number): string {
    return `Đã có ${valueCount} tài sản / lô mang giá trị của thuộc tính này - không đổi được kiểu dữ liệu`;
}

export function optionUsageLabel(count: number): string {
    return `${count} đang dùng`;
}

export function optionInUseTooltip(count: number): string {
    return `Đang được ${count} tài sản / lô dùng - không bỏ được`;
}