import { PermissionRequirement } from "@core/auth/permission-requirement";

// Một mục menu; "permission" để trống = ai đăng nhập cũng thấy; mảng = một trong các quyền (any-of)
export interface MenuItem {
    label: string;
    icon: string;
    url: string;
    permission?: PermissionRequirement;
}