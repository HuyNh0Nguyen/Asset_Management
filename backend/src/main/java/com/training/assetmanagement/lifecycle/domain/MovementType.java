package com.training.assetmanagement.lifecycle.domain;

// Loại biến động của asset_movements - khớp ck_asset_movements_event_type
// T01...T12: Mỗi mã là một cạnh của máy trạng thái tài sản; cặp trạng thái bị CHECK khóa theo từng cạnh.
// Ghi nhóm Tài chính [TC] (nguyên giá, khấu hao, số hóa đơn) KHÔNG sinh biến động - chỉ ghi Audit Log
public enum MovementType {

    // Nhập tài sản / lô: NULL -> AVAILABLE - dòng khai sinh
    T01,
    // Bàn giao theo phiếu đã duyệt: AVAILABLE -> ALLOCATED; bắt buộc allocation_id
    T02,
    // Thu hồi từ người giữ: ALLOCATED -> RECALLED; bắt buộc allocation_id
    T03,
    // Bảo trì khi đang dùng: ALLOCATED -> IN_MAINTENANCE; chỉ tài sản cá biệt, vẫn gắn người giữ;
    // bắt buộc maintenance_ticket_id + allocation_id
    T04,
    // Bảo trì trong kho: AVAILABLE -> IN_MAINTENANCE; bắt buộc maintenance_ticket_id
    T05,
    // Kiểm định kết luận cần sửa: RECALLED -> IN_MAINTENANCE; bắt buộc maintenance_ticket_id
    T06,
    // Sửa xong, trả người giữ: IN_MAINTENANCE -> ALLOCATED; chỉ tài sản cá biệt;
    // bắt buộc maintenance_ticket_id + allocation_id
    T07,
    // Sửa xong, nhập kho: IN_MAINTENANCE -> AVAILABLE; bắt buộc maintenance_ticket_id
    T08,
    // Không sửa được: IN_MAINTENANCE -> RECALLED; bắt buộc maintenance_ticket_id
    T09,
    // Rút khỏi lưu thông: AVAILABLE -> RECALLED; bắt buộc note (lý do rút)
    T10,
    // Kiểm định đạt, nhập lại kho: RECALLED -> AVAILABLE
    T11,
    // Thực hiện thanh lý theo phiếu đã duyệt: RECALLED -> DISPOSED (trạng thái cuối); bắt buộc request_id
    T12,
    // Điều chuyển nguyên tài sản / nguyên lô sang đơn vị quản lý khác: Trạng thái giữ nguyên
    // (AVAILABLE hoặc RECALLED); bắt buộc from_unit_id khác to_unit_id
    TRANSFER,
    // Tách lô: Dòng của lô gốc giữ nguyên trạng thái; dòng của lô mới NULL -> AVAILABLE / RECALLED
    // (khai sinh lô mới); related_batch_id trỏ chéo giữa hai lô
    BATCH_SPLIT,
    // Kiểm định kết luận không dùng được: RECALLED -> RECALLED, không đổi trạng thái; bắt buộc note
    INSPECTION
}
