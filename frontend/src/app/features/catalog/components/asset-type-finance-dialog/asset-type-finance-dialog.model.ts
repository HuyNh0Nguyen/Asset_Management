import { AssetTypeResponse, UpdateAssetTypeFinanceRequest } from "@api/models";
import { Observable } from "rxjs";

export interface AssetTypeFinanceDialogData {
    type: AssetTypeResponse;
    // Trang truyền vào (gọi store) - hộp thoại không phụ thuộc store nào
    save: (id: string, body: UpdateAssetTypeFinanceRequest) => Observable<AssetTypeResponse>;
}

// Loại vừa lưu; null = dữ liệu / quyền đã đổi ở nơi khác -> bên gọi nạp lại; undefined = hủy
export type AssetTypeFinanceResult = AssetTypeResponse | null;