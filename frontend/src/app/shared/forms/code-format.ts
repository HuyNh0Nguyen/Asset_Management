// Khớp CodeFormat của backend: mã đơn vị, cấp bậc, vai trò, quy trình
export const CODE_PATTERN = /^[A-Z0-9_]+$/;
export const CODE_MAX_LENGTH = 50;
export const NAME_MAX_LENGTH = 255;
export const DESCRIPTION_MAX_LENGTH = 2000;

// Khớp ContactFormat của backend - điện thoại / email của người dùng và nhà cung cấp
// Chép nguyên giá trị PHONE_PATTERN đang có trong features/users/data/user-ui.ts sang đây
export const PHONE_PATTERN = /^(0|\+84)[0-9]{9,10}$/;
export const EMAIL_MAX_LENGTH = 255;