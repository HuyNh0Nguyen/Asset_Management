import { AssetTypeResponse } from "@api/models";

// type vắng mặt = thêm mới
export interface AssetTypeFormDialogData {
    type?: AssetTypeResponse;
}

// Loại vừa lưu; null = dữ liệu đã đổi ở nơi khác, bên gọi nạp lại; đóng không kết quả (undefined) = hủy
export type AssetTypeFormResult = AssetTypeResponse | null;