import { ErrorCode } from "@api/models";

// Thiếu một mã lỗi là lỗi biên dịch - backend thêm mã thì FE buộc thêm nhãn
export const ERROR_MESSAGES_VI: Record<ErrorCode, string> = {

    // 400 - dữ liệu đầu vào
    [ErrorCode.VALIDATION_FAILED]: 'Dữ liệu nhập chưa hợp lệ, vui lòng kiểm tra lại',
    [ErrorCode.MALFORMED_REQUEST]: 'Yêu cầu không đúng định dạng',
    [ErrorCode.UNKNOWN_FIELD]: 'Yêu cầu chứa trường không được hỗ trợ',

    // 401/403 - xác thực, phân quyền
    [ErrorCode.UNAUTHORIZED]: 'Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại',
    [ErrorCode.INVALID_CREDENTIALS]: 'Tên đăng nhập hoặc mật khẩu không chính xác',
    [ErrorCode.ACCOUNT_LOCKED]: 'Tài khoản tạm khóa do đăng nhập sai nhiều lần, vui lòng thử lại sau 5 phút',
    [ErrorCode.ACCOUNT_DISABLED]: 'Tài khoản đã bị vô hiệu hóa, vui lòng liên hệ quản trị viên',
    [ErrorCode.SESSION_EXPIRED]: 'Phiên đăng nhập đã kết thúc, vui lòng đăng nhập lại',
    [ErrorCode.FORBIDDEN]: 'Bạn không có quyền thực hiện thao tác này',
    [ErrorCode.FIELD_GROUP_FORBIDDEN]: 'Yêu cầu chạm tới nhóm thông tin bạn không được phép (Kỹ thuật ↔ Tài chính)',
    [ErrorCode.PASSWORD_CHANGE_REQUIRED]: 'Bạn cần đổi mật khẩu trước khi tiếp tục',
    [ErrorCode.ORG_UNIT_OUT_OF_SCOPE]: 'Bạn không có quyền nhập tài sản vào đơn vị này',

    // 404/405/409/415
    [ErrorCode.RESOURCE_NOT_FOUND]: 'Không tìm thấy dữ liệu yêu cầu',
    [ErrorCode.METHOD_NOT_ALLOWED]: 'Thao tác không được hỗ trợ',
    [ErrorCode.CONFLICT]: 'Dữ liệu đã được xử lý bởi thao tác khác, vui lòng tải lại',
    [ErrorCode.UNSUPPORTED_MEDIA_TYPE]: 'Định dạng dữ liệu gửi lên không được hỗ trợ',
    [ErrorCode.ORG_UNIT_CODE_DUPLICATE]: 'Mã đơn vị đã tồn tại',
    [ErrorCode.RANK_CODE_DUPLICATE]: 'Mã cấp bậc đã tồn tại',
    [ErrorCode.RANK_SENIORITY_DUPLICATE]: 'Số thứ bậc đã được dùng cho cấp bậc khác',
    [ErrorCode.USERNAME_DUPLICATE]: 'Tên đăng nhập đã tồn tại',
    [ErrorCode.EMAIL_DUPLICATE]: 'Email đã được dùng cho tài khoản khác',
    [ErrorCode.ROLE_CODE_DUPLICATE]: 'Mã vai trò đã tồn tại',
    [ErrorCode.ASSET_TYPE_CODE_DUPLICATE]: 'Mã loại tài sản đã tồn tại',
    [ErrorCode.ATTRIBUTE_CODE_DUPLICATE]: 'Mã thuộc tính đã có trong loại này (kể cả thuộc tính đang ngừng dùng - hãy kích hoạt lại)',
    [ErrorCode.SUPPLIER_CODE_DUPLICATE]: 'Mã nhà cung cấp đã tồn tại',
    [ErrorCode.ASSET_SERIAL_DUPLICATE]: 'Số serial đã tồn tại trong loại tài sản này (kể cả tài sản đã thanh lý)',

    // 422
    [ErrorCode.FILE_TOO_LARGE]: 'Tệp vượt quá dung lượng cho phép',
    [ErrorCode.UNSUPPORTED_FILE_TYPE]: 'Chỉ nhận ảnh JPEG, PNG hoặc WebP',
    [ErrorCode.PASSWORD_SAME_AS_CURRENT]: 'Mật khẩu mới phải khác mật khẩu đang dùng',
    [ErrorCode.USER_NOT_ACTIVE]: 'Tài khoản đã bị vô hiệu hóa, không thể thực hiện thao tác này',
    [ErrorCode.ORG_UNIT_COMPANY_NOT_ALLOWED]: 'Không thể tạo thêm đơn vị cấp Công ty',
    [ErrorCode.ORG_UNIT_INVALID_PARENT_TYPE]: 'Đơn vị cha không phù hợp với loại đơn vị',
    [ErrorCode.ORG_UNIT_PARENT_CYCLE]: 'Không thể chuyển đơn vị vào chính nó hoặc đơn vị con của nó',
    [ErrorCode.ORG_UNIT_PARENT_INACTIVE]: 'Đơn vị cha đang ngừng hoạt động',
    [ErrorCode.ORG_UNIT_ROOT_IMMUTABLE]: 'Không thể thực hiện thao tác này với đơn vị gốc',
    [ErrorCode.ORG_UNIT_HEAD_NOT_ACTIVE]: 'Trưởng đơn vị phải là người dùng đang hoạt động',
    [ErrorCode.ORG_UNIT_HEAD_OUTSIDE_SUBTREE]: 'Trưởng đơn vị phải thuộc đơn vị này hoặc một đơn vị con',
    [ErrorCode.ORG_UNIT_MOVE_DETACHES_HEAD]: 'Đơn vị này đang chứa trưởng của đơn vị cấp trên - hãy chỉ định trưởng khác cho đơn vị đó trước khi chuyển',
    [ErrorCode.ORG_UNIT_NOT_EMPTY]: 'Đơn vị còn người dùng, đơn vị con hoặc tài sản đang hoạt động',
    [ErrorCode.ORG_UNIT_IN_USE]: 'Đơn vị còn dữ liệu tham chiếu nên không thể xóa',
    [ErrorCode.ORG_UNIT_INACTIVE]: 'Đơn vị đã ngừng hoạt động, vui lòng chọn đơn vị khác',
    [ErrorCode.ORG_UNIT_TYPE_NOT_ALLOWED]: 'Loại đơn vị không phù hợp',
    [ErrorCode.RANK_IN_USE]: 'Cấp bậc đang được sử dụng, chỉ có thể đổi tên',
    [ErrorCode.LAST_ACTIVE_ADMIN]: 'Hệ thống phải còn ít nhất một quản trị viên đang hoạt động',
    [ErrorCode.USER_DEACTIVATION_BLOCKED]: 'Người dùng còn giữ tài sản hoặc đang được chỉ định trong quy trình duyệt',
    [ErrorCode.HEAD_REPLACEMENT_MISMATCH]: 'Danh sách đơn vị cần chọn trưởng thay thế đã thay đổi, vui lòng chọn lại',
    [ErrorCode.ROLE_SYSTEM_LOCKED]: 'Vai trò hệ thống không thể sửa hoặc xóa',
    [ErrorCode.ROLE_PERMISSION_SCOPE_INVALID]: 'Phạm vi không hợp lệ với quyền đã chọn',
    [ErrorCode.ROLE_PERMISSION_ADMIN_ONLY]: 'Quyền này chỉ thuộc vai trò Quản trị hệ thống',
    [ErrorCode.ROLE_IN_USE]: 'Vai trò đang được sử dụng nên không thể xóa',
    [ErrorCode.IMAGE_DIMENSIONS_TOO_LARGE]: 'Ảnh có kích thước quá lớn (tối đa 40 megapixel)',
    [ErrorCode.ASSET_TYPE_TRACKING_MODE_LOCKED]: 'Loại đã có tài sản hoặc lô nên không đổi được phương thức quản lý',
    [ErrorCode.ASSET_TYPE_IN_USE]: 'Loại tài sản đang được sử dụng nên không thể xóa - hãy dùng Ngừng dùng',
    [ErrorCode.ASSET_TYPE_INACTIVE]: 'Loại tài sản đã ngừng dùng, vui lòng chọn loại khác',
    [ErrorCode.ASSET_TYPE_TRACKING_MODE_MISMATCH]: 'Loại tài sản không đúng phương thức quản lý',
    [ErrorCode.ATTRIBUTE_TYPE_CHANGE_BLOCKED]: 'Đã có tài sản hoặc lô mang giá trị của thuộc tính này nên không đổi được kiểu dữ liệu',
    [ErrorCode.ATTRIBUTE_OPTION_IN_USE]: 'Lựa chọn đang được tài sản hoặc lô sử dụng nên không bỏ được',
    [ErrorCode.SUPPLIER_IN_USE]: 'Nhà cung cấp đã được tài sản, lô hoặc phiếu bảo trì tham chiếu nên không thể xóa - hãy dùng Ngừng dùng',
    [ErrorCode.SUPPLIER_INACTIVE]: 'Nhà cung cấp đã ngừng dùng, vui lòng chọn nhà cung cấp khác',
    [ErrorCode.ASSET_READ_ONLY]: 'Tài sản đã thanh lý - chỉ xem, không sửa được',
    [ErrorCode.BATCH_QUANTITY_LOCKED]: 'Lô đã có biến động nên không đổi được số lượng nhập',
    [ErrorCode.ASSET_DELETION_BLOCKED]: 'Tài sản đã có biến động hoặc đã được tham chiếu - không xóa được, chỉ có thể thanh lý',

    // 5xx
    [ErrorCode.INTERNAL_ERROR]: 'Hệ thống gặp lỗi, vui lòng thử lại sau',
    [ErrorCode.STORAGE_ERROR]: 'Không lưu được tệp, vui lòng thử lại sau',
    [ErrorCode.NOT_IMPLEMENTED]: 'Chức năng đang được xây dựng',
};

export const NETWORK_ERROR_MESSAGE_VI = 'Không kết nối được máy chủ, vui lòng kiểm tra mạng';
export const UNKNOWN_ERROR_MESSAGE_VI = 'Đã có lỗi xảy ra, vui lòng thử lại';

// Trạng thái 0 = không tới được máy chủ
export function resolveErrorMessage(status: number, code?: ErrorCode | null): string {
    if (status === 0) {
        return NETWORK_ERROR_MESSAGE_VI;
    }
    return code ? ERROR_MESSAGES_VI[code] : UNKNOWN_ERROR_MESSAGE_VI;
}