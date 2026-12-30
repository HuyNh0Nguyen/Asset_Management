// Câu hiển thị phần tài chính của loại tài sản
export enum CatalogFinanceMessage {
    CARD_TITLE = 'Thông số tài chính',
    TYPE_LABEL = 'Loại tài sản',
    PRICE_LABEL = 'Đơn giá tham chiếu',
    MONTHS_LABEL = 'Số tháng khấu hao mặc định',
    NOT_SET = 'Chưa khai',
    PRICE_NOT_SET = 'Chưa khai - loại chưa mở đề xuất',
    PRICE_EMPTY_HINT = 'Để trống = loại chưa mở đề xuất',
    MONTHS_HINT = 'Điền sẵn khi Kế toán ghi nhận tài chính tài sản / lô thuộc loại này',
    DIALOG_TITLE = 'Sửa thông số tài chính',
    EDIT = 'Sửa',
    SAVED = 'Đã lưu thông số tài chính của loại',
    MUST_BE_INTEGER = 'phải là số nguyên',
    MIN_PREFIX = 'tối thiểu là',
    MAX_PREFIX = 'tối đa là',
    INVALID = 'không hợp lệ',
    MONTH_UNIT = 'tháng',
}